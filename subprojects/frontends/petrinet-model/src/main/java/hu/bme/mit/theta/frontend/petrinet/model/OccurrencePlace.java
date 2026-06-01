package hu.bme.mit.theta.frontend.petrinet.model;

import java.util.Set;

public class OccurrencePlace extends Identified {
    private static int cnt = 0;

    /** The corresponding place in the original net */
    private final Place place;

    /** Immediate predecessor transitions (at most one) in the unfolding */
    private final Set<OccurrenceTransition> preds;

    /**
     * @param place The corresponding place in the original net
     * @param preds Immediate predecessor transitions (at most one) in the
     *              unfolding
     */
    public OccurrencePlace(
        final Place place,
        final Set<OccurrenceTransition> preds
    ) {
        super(place.getId() + "_" + cnt++);
        this.place = place;
        this.preds = preds;
    }
    
    /** The corresponding place in the original net */
    public Place getPlace() {
        return this.place;
    }

    /** Immediate predecessor transitions (at most one) in the unfolding */
    public Set<OccurrenceTransition> getPreds() {
        return this.preds;
    }
}
