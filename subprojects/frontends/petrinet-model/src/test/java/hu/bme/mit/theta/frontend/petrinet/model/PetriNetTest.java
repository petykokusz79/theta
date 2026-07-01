package hu.bme.mit.theta.frontend.petrinet.model;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import hu.bme.mit.theta.common.Tuple2;
import org.junit.jupiter.api.Test;

import hu.bme.mit.theta.common.visualization.Graph;
import hu.bme.mit.theta.common.visualization.writer.GraphvizWriter;

public class PetriNetTest {
    PetriNet pn(final int ps, final int ts) {
        return new PetriNet(
            "petriNet",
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
    void testUnfold() throws FileNotFoundException {
        PetriNet n1 = pn(6, 6);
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

//        PetriNet n2 = pn(4, 5);
//        n2.getPlaces().get(0).setInitialMarking(1);
//        n2.getPtArcs().addAll(List.of(
//            pt(n2, 1, 1), pt(n2, 1, 2), pt(n2, 2, 3), pt(n2, 3, 4), pt(n2, 4, 5)
//        ));
//        n2.getTpArcs().addAll(List.of(
//            tp(n2, 1, 2), tp(n2, 2, 3), tp(n2, 3, 4), tp(n2, 4, 4), tp(n2, 5, 1)
//        ));
         PetriNet n2 = pn(3, 4);
         n2.getPlaces().get(0).setInitialMarking(1);
         n2.getPtArcs().addAll(List.of(
             pt(n2, 1, 1), pt(n2, 1, 2), pt(n2, 2, 3), pt(n2, 3, 4)
         ));
         n2.getTpArcs().addAll(List.of(
             tp(n2, 1, 2), tp(n2, 2, 3), tp(n2, 3, 3), tp(n2, 4, 1)
         ));

         PetriNet n3 = pn(3, 2);
         n3.getPlaces().getFirst().setInitialMarking(1);
         n3.getPlaces().get(1).setInitialMarking(1);
         n3.getPtArcs().addAll(List.of(
             pt(n3, 1, 1), pt(n3, 2, 1), pt(n3, 3, 2)
         ));
         n3.getTpArcs().addAll(List.of(
             tp(n3, 1, 3), tp(n3, 2, 1), tp(n3, 2, 2)
         ));

        List<Tuple2<Graph, String>> graphs = List.of(
            Tuple2.of(n1.toGraph(), "n1"),
            Tuple2.of(UnfoldingKt.unfold(n1, 20).toGraph(), "n1u"),
            Tuple2.of(n2.toGraph(), "n2"),
            Tuple2.of(UnfoldingKt.unfold(n2, 8).toGraph(), "n2u"),
            Tuple2.of(n3.toGraph(), "n3"),
            Tuple2.of(UnfoldingKt.unfold(n3, 8).toGraph(), "n3u")
        );
        for (Tuple2<Graph, String> g : graphs) {
            GraphvizWriter.getInstance().writeFile(
                g.component1(),
                new File("out4839" + g.component2() + ".txt")
            );
        }
    }
}
