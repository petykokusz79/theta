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

import java.util.ArrayList;
import java.util.List;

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
}
