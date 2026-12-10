/*
 *  Copyright 2026 Budapest University of Technology and Economics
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

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public class PetriNetLESTest {
    PetriNet pn(final String id, final int ps, final int ts) {
        return new PetriNet(
            id,
            IntStream
                .range(0, ps)
                .mapToObj(i -> new Place("p" + (i + 1)))
                .toList(),
            IntStream
                .range(0, ts)
                .mapToObj(i -> new Transition("t" + (i + 1)))
                .toList(),
            new ArrayList<>(),
            new ArrayList<>()
        );
    }

    PTArc pt(final PetriNet pn, final int p, final int t) {
        Place place = pn.getPlaces().get(p - 1);
        Transition transition = pn.getTransitions().get(t - 1);
        var res = new PTArc("p" + p + "t" + t, place, transition);
        place.getOutgoingArcs().add(res);
        transition.getIncomingArcs().add(res);
        return res;
    }

    TPArc tp(final PetriNet pn, final int t, final int p) {
        Transition transition = pn.getTransitions().get(t - 1);
        Place place = pn.getPlaces().get(p - 1);
        var res = new TPArc("t" + t + "p" + p, transition, place);
        transition.getOutgoingArcs().add(res);
        place.getIncomingArcs().add(res);
        return res;
    }

    @Test
    void testRelations() {
        PetriNet n1 = pn("n1", 6, 6);
        n1.getPlaces().get(0).setInitialMarking(1);
        n1.getPlaces().get(1).setInitialMarking(1);
        n1.getPtArcs().addAll(List.of(
            pt(n1, 1, 1), pt(n1, 2, 2), pt(n1, 2, 3), pt(n1, 3, 4),
            pt(n1, 3, 5), pt(n1, 4, 4), pt(n1, 5, 5), pt(n1, 6, 6)
        ));
        n1.getTpArcs().addAll(List.of(
            tp(n1, 1, 3), tp(n1, 2, 4), tp(n1, 3, 5), tp(n1, 4, 6),
            tp(n1, 5, 6), tp(n1, 6, 1), tp(n1, 6, 2)
        ));
        PetriNetLES les = new PetriNetLES(n1);
        List<PetriNetEvent> es = n1
            .getTransitions()
            .stream()
            .map(t ->
                les
                    .getEvents()
                    .stream()
                    .filter(u -> u.getT().getTrans().equals(t))
                    .findFirst()
                    .get()
            )
            .toList();
        assertTrue(les.lessThan(es.get(0), es.get(3)));
        assertFalse(les.lessThan(es.get(3), es.get(0)));
        assertFalse(les.lessThan(es.get(1), es.get(4)));
        assertTrue(les.conflicting(es.get(3), es.get(4)));
        assertFalse(les.conflicting(es.get(0), es.get(1)));
    }
}
