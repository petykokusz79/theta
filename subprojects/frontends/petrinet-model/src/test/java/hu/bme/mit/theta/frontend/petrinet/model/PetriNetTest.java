package hu.bme.mit.theta.frontend.petrinet.model;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import hu.bme.mit.theta.common.Tuple2;
import hu.bme.mit.theta.frontend.petrinet.pnml.XMLPnmlToPetrinet;
import org.junit.jupiter.api.Test;

import hu.bme.mit.theta.common.visualization.Graph;
import hu.bme.mit.theta.common.visualization.writer.GraphvizWriter;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathExpressionException;

public class PetriNetTest {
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
    void testUnfold() throws FileNotFoundException {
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

//        PetriNet n2 = pn(4, 5);
//        n2.getPlaces().get(0).setInitialMarking(1);
//        n2.getPtArcs().addAll(List.of(
//            pt(n2, 1, 1), pt(n2, 1, 2), pt(n2, 2, 3), pt(n2, 3, 4), pt(n2, 4, 5)
//        ));
//        n2.getTpArcs().addAll(List.of(
//            tp(n2, 1, 2), tp(n2, 2, 3), tp(n2, 3, 4), tp(n2, 4, 4), tp(n2, 5, 1)
//        ));
         PetriNet n2 = pn("n2", 3, 4);
         n2.getPlaces().getFirst().setInitialMarking(1);
         n2.getPtArcs().addAll(List.of(
             pt(n2, 1, 1), pt(n2, 1, 2), pt(n2, 2, 3), pt(n2, 3, 4)
         ));
         n2.getTpArcs().addAll(List.of(
             tp(n2, 1, 2), tp(n2, 2, 3), tp(n2, 3, 3), tp(n2, 4, 1)
         ));

         PetriNet n3 = pn("n3", 3, 2);
         n3.getPlaces().getFirst().setInitialMarking(1);
         n3.getPlaces().get(1).setInitialMarking(1);
         n3.getPtArcs().addAll(List.of(
             pt(n3, 1, 1), pt(n3, 2, 1), pt(n3, 3, 2)
         ));
         n3.getTpArcs().addAll(List.of(
             tp(n3, 1, 3), tp(n3, 2, 1), tp(n3, 2, 2)
         ));

         PetriNet n4 = pn("n4", 6, 5);
         n4.getPlaces().getFirst().setInitialMarking(1);
         n4.getPtArcs().addAll(List.of(
             pt(n4, 1, 1), pt(n4, 2, 2), pt(n4, 3, 3),
             pt(n4, 4, 4), pt(n4, 5, 4), pt(n4, 2, 5)
         ));
         n4.getTpArcs().addAll(List.of(
             tp(n4, 1, 2), tp(n4, 1, 3), tp(n4, 2, 4),
             tp(n4, 3, 5), tp(n4, 4, 6), tp(n4, 5, 4)
         ));

         PetriNet n5 = pn("n5", 4, 5);
         n5.getPlaces().getFirst().setInitialMarking(1);
         n5.getPtArcs().addAll(List.of(
             pt(n5, 1, 1), pt(n5, 1, 3), pt(n5, 2, 2),
             pt(n5, 2, 3), pt(n5, 3, 4), pt(n5, 4, 5)
         ));
         n5.getTpArcs().addAll(List.of(
             tp(n5, 1, 2), tp(n5, 2, 1), tp(n5, 3, 3),
             tp(n5, 4, 1)
         ));

         PetriNet n6 = pn("n6", 4, 5);
         n6.getPlaces().getFirst().setInitialMarking(1);
         n6.getPtArcs().addAll(List.of(
             pt(n6, 1, 1), pt(n6, 1, 2), pt(n6, 2, 3),
             pt(n6, 3, 4), pt(n6, 3, 5), pt(n6, 4, 5)
         ));
         n6.getTpArcs().addAll(List.of(
             tp(n6, 1, 2), tp(n6, 2, 3), tp(n6, 3, 4),
             tp(n6, 4, 1)
         ));

        for (PetriNet n : List.of(n1, n2, n3, n4, n5, n6)) {
            List<Tuple2<Graph, String>> pairs = List.of(
                Tuple2.of(n.toGraph(), n.getId()),
                Tuple2.of(UnfoldingKt.unfold(n, 0).toGraph(), n.getId() + "u")
            );
            for (Tuple2<Graph, String> p : pairs) {
                GraphvizWriter.getInstance().writeFile(
                    p.component1(),
                    new File("out4839" + p.component2() + ".txt")
                );
            }
            System.out.println(n.getId());
            System.out.println("  deadlock: " + UnfoldingKt.deadlock(n));
            System.out.println("  dead places: " + UnfoldingKt.deadPlaces(n));
            System.out.println("  dead transitions: " + UnfoldingKt.deadTransitions(n));

            try {
                PetriNet petriNet = XMLPnmlToPetrinet.parse(
                    "/home/peti/1_projects/uni/szakdoga/Echo/PT/echo-d2r9.pnml",
                    ""
                );
                System.out.println(UnfoldingKt.deadPlaces(petriNet).isEmpty());
            } catch (
                ParserConfigurationException | IOException | SAXException |
                XPathExpressionException e
            ) {
                throw new RuntimeException(e);
            }
        }
    }
}
