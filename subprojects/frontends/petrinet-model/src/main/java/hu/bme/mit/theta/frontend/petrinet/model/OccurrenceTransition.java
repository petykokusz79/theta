package hu.bme.mit.theta.frontend.petrinet.model;

import java.util.Set;

public class OccurrenceTransition extends Identified {
    private static int cnt = 0;

    /** The corresponding transition in the original net */
    private final Transition trans;

    /** Immediate predecessor places in the unfolding */
    private final Set<OccurrencePlace> preds;

    /**
     * @param trans The corresponding transition in the original net
     * @param preds Immediate predecessor places in the unfolding
     */
    public OccurrenceTransition(
        final Transition trans,
        final Set<OccurrencePlace> preds
    ) {
        super(trans.getId() + "_" + cnt++);
        this.trans = trans;
        this.preds = preds;
    }

    /** The corresponding transition in the original net */
    public Transition getTrans() {
        return this.trans;
    }

    /** Immediate predecessor places in the unfolding */
    public Set<OccurrencePlace> getPreds() {
        return this.preds;
    }
}
