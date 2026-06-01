/*
 *  Copyright 2025 Budapest University of Technology and Economics
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package hu.bme.mit.theta.frontend.petrinet.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import hu.bme.mit.theta.common.visualization.EdgeAttributes;
import hu.bme.mit.theta.common.visualization.Graph;
import hu.bme.mit.theta.common.visualization.NodeAttributes;
import hu.bme.mit.theta.common.visualization.Shape;

public final class PetriNet extends Identified {
    private String name;

    private List<Place> places = new ArrayList<>();
    private List<Transition> transitions = new ArrayList<>();
    private List<PTArc> ptArcs = new ArrayList<>();
    private List<TPArc> tpArcs = new ArrayList<>();

    public PetriNet(final String id) {
        super(id);
    }
    
    public PetriNet(
        final String id,
        final List<Place> places,
        final List<Transition> transitions,
        final List<PTArc> ptArcs,
        final List<TPArc> tpArcs
    ) {
        super(id);
        this.places = places;
        this.transitions = transitions;
        this.ptArcs = ptArcs;
        this.tpArcs = tpArcs;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public List<Place> getPlaces() {
        return places;
    }

    public List<Transition> getTransitions() {
        return transitions;
    }

    public List<PTArc> getPtArcs() {
        return ptArcs;
    }

    public List<TPArc> getTpArcs() {
        return tpArcs;
    }

    @Override
    public String toString() {
        return getId()
                + "("
                + places.size()
                + " places, "
                + transitions.size()
                + " transitions, "
                + (ptArcs.size() + tpArcs.size())
                + " arcs)";
    }

    public Graph toGraph() {
        final Graph res = new Graph("petriNet", "petriNet");
        this.getPlaces().forEach(p -> {
            final NodeAttributes nAttributes = NodeAttributes.builder()
                .label(p.getId())
                .build();
            res.addNode(p.getId(), nAttributes);
        });
        this.getTransitions().forEach(t -> {
            final NodeAttributes nAttributes = NodeAttributes.builder()
                .label(t.getId())
                .shape(Shape.RECTANGLE)
                .build();
            res.addNode(t.getId(), nAttributes);
        });
        this.getPtArcs().forEach(arc -> {
            res.addEdge(
                arc.getSource().getId(),
                arc.getTarget().getId(),
                EdgeAttributes.builder().build()
            );
        });
        this.getTpArcs().forEach(arc -> {
            res.addEdge(
                arc.getSource().getId(),
                arc.getTarget().getId(),
                EdgeAttributes.builder().build()
            );
        });
        return res;
    }

    private Set<OccurrenceTransition> predecessors(Set<OccurrencePlace> s) {
        return s.stream()
            .flatMap(p -> p.getPreds().stream())
            .flatMap(t -> localConfig(t).stream())
            .collect(Collectors.toSet());
    }

    private Set<OccurrenceTransition> localConfig(OccurrenceTransition t) {
        Set<OccurrenceTransition> s = new HashSet<>(List.of(t));
        while (
            s.addAll(
                s.stream()
                    .flatMap(tr ->
                        tr.getPreds().stream()
                            .flatMap(p -> p.getPreds().stream())
                    )
                    .toList()
            )
        );
        return s;
    }

    // private boolean isPath(OccurrencePlace older, OccurrencePlace newer) {
    //     Queue<OccurrencePlace> waitList = new ArrayDeque<>(List.of(newer));
    //     while (!waitList.isEmpty()) {
            
    //     }
    // }

    // private boolean isConflicting(OccurrencePlace older, OccurrencePlace newer) {

    // }

    private void genTrans(
        Set<OccurrencePlace> s,
        PriorityQueue<OccurrenceTransition> q,
        UnfoldedPetriNet res
    ) {
        if (
            this.getTransitions().stream().noneMatch(t ->
                t.getIncomingArcs().stream()
                    .map(PTArc::getSource)
                    .collect(Collectors.toSet())
                    .containsAll(
                        s.stream().map(OccurrencePlace::getPlace).toList()
                    )
            )
        ) { // places are not subset of any transition's input
            return;
        }
        Set<OccurrenceTransition> pr = predecessors(s);
        if (
            pr.stream().anyMatch(t1 ->
                pr.stream().anyMatch(t2 ->
                    t1 != t2 && !Collections.disjoint(
                        t1.getPreds(),
                        t2.getPreds()
                    )
                )
            )
        ) { // forward conflict between transitions (common input place)
            return;
        }

        this.getTransitions().stream()
            .filter(t ->
                new HashSet<>(
                    t.getIncomingArcs().stream().map(PTArc::getSource).toList()
                ).equals(new HashSet<>(
                    s.stream().map(OccurrencePlace::getPlace).toList()
                ))
            )
            .forEach(t -> {
                var newTrans = new OccurrenceTransition(t, s);
                res.getTransitions().add(newTrans);
                q.add(newTrans);
            });
        
        int minIdx = s.stream()
            .map(res.getPlaces()::indexOf)
            .min(Integer::compareTo)
            .orElseThrow();
        List<OccurrencePlace> notConcurrent = predecessors(s).stream()
            .flatMap(t -> t.getPreds().stream())
            .toList();
        IntStream
            .range(0, res.getPlaces().size())
            .filter(x -> x < minIdx)
            .mapToObj(res.getPlaces()::get)
            .filter(p ->
                !s.stream()
                    .map(OccurrencePlace::getPlace)
                    .toList()
                    .contains(p.getPlace())
            )
            .filter(p -> !notConcurrent.contains(p))
            // .filter(p -> s.stream().noneMatch(place -> isConflicting(p, place)))
                // p is older than place
            .forEach(p -> {
                Set<OccurrencePlace> newSet = new HashSet<>(s);
                newSet.add(p);
                genTrans(newSet, q, res);
            });
    }

    private Set<Place> finalState(Set<OccurrenceTransition> c, UnfoldedPetriNet res) {
        return new HashSet<>(res.getPlaces()
            .stream()
            .filter(p -> c.containsAll(p.getPreds()))
            .filter(p -> !c.stream()
                .flatMap(t -> t.getPreds().stream())
                .toList()
                .contains(p)
            )
            .map(OccurrencePlace::getPlace)
            .toList()
        );
    }

    private boolean isCutoffPoint(
        OccurrenceTransition t,
        UnfoldedPetriNet res,
        Map<Set<Place>, List<OccurrenceTransition>> hashTable
    ) {
        Set<OccurrenceTransition> c = localConfig(t);
        Set<Place> s = finalState(c, res);
        s.addAll(
            t.getTrans()
                .getOutgoingArcs()
                .stream()
                .map(a -> a.getTarget())
                .toList()
        );
        List<OccurrenceTransition> l = hashTable.get(s);
        if (l == null) {
            hashTable.put(s, new ArrayList<>(List.of(t)));
            return false;
        }
        for (OccurrenceTransition t2 : l) {
            Set<OccurrenceTransition> c2 = localConfig(t2);
            if (c2.size() < c.size() && s.equals(finalState(c2, res))) {
                return true;
            }
        }
        l.add(t);
        return false;
    }

    public UnfoldedPetriNet unfold(int placeLimit) {
        var res = new UnfoldedPetriNet();
        var q = new PriorityQueue<OccurrenceTransition>((t1, t2) ->
            localConfig(t1).size() - localConfig(t2).size()
        );
        
        this.getPlaces().stream()
            .filter(p -> p.getInitialMarking() > 0)
            .forEach(p -> {
                var newPlace = new OccurrencePlace(p, Set.of());
                res.getPlaces().add(newPlace);
                genTrans(Set.of(newPlace), q, res);
            });
        
        Map<Set<Place>, List<OccurrenceTransition>> hashTable = new HashMap<>();
        while (!q.isEmpty()) {
            OccurrenceTransition t = q.poll();
            if (
                /**/
                res.getPlaces().size() >= placeLimit
                /*/
                isCutoffPoint(t, res, hashTable)
                /**/
            ) {
                continue;
            }
            t.getTrans().getOutgoingArcs().stream()
                .map(TPArc::getTarget)
                .forEach(p -> {
                    var newPlace = new OccurrencePlace(p, Set.of(t));
                    res.getPlaces().add(newPlace);
                    genTrans(Set.of(newPlace), q, res);
                });
        }

        return res;
    }
}
