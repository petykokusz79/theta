package hu.bme.mit.theta.frontend.petrinet.model;

import java.util.ArrayList;
import java.util.List;

import hu.bme.mit.theta.common.visualization.EdgeAttributes;
import hu.bme.mit.theta.common.visualization.Graph;
import hu.bme.mit.theta.common.visualization.NodeAttributes;
import hu.bme.mit.theta.common.visualization.Shape;

public class UnfoldedPetriNet {
    private List<OccurrencePlace> places = new ArrayList<>();
    private List<OccurrenceTransition> transitions = new ArrayList<>();

    public UnfoldedPetriNet() {}

    public List<OccurrencePlace> getPlaces() {
        return this.places;
    }

    public List<OccurrenceTransition> getTransitions() {
        return this.transitions;
    }

    public Graph toGraph() {
        final Graph res = new Graph("unfoldedPetriNet", "unfoldedPetriNet");
        this.getPlaces().forEach(p -> {
            final NodeAttributes nAttributes = NodeAttributes.builder()
                .label(p.getPlace().getId())
                .build();
            res.addNode(p.getId(), nAttributes);            
        });
        this.getTransitions().forEach(t -> {
            final NodeAttributes nAttributes = NodeAttributes.builder()
                .label(t.getTrans().getId())
                .shape(Shape.RECTANGLE)
                .build();
            res.addNode(t.getId(), nAttributes);
        });
        this.getTransitions().forEach(t -> {
            t.getPreds().forEach(p -> {
                res.addEdge(
                    p.getId(),
                    t.getId(),
                    EdgeAttributes.builder().build()
                );
            });
        });
        this.getPlaces().forEach(p -> {
            p.getPreds().forEach(t -> {
                res.addEdge(
                    t.getId(),
                    p.getId(),
                    EdgeAttributes.builder().build()
                );
            });
        });
        return res;
    }
}
