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

package hu.bme.mit.theta.frontend.petrinet.model

import java.util.PriorityQueue
import kotlin.collections.flatMap

private fun predecessors(
    s: Set<OccurrencePlace>
): Set<OccurrenceTransition> {
    return s
        .flatMap(OccurrencePlace::getPreds)
        .flatMap { localConfig(it) }
        .toSet()
}

private fun localConfig(
    t: OccurrenceTransition
): Set<OccurrenceTransition> {
    val s = mutableSetOf(t)
    while (s.addAll(s.flatMap { it.preds.flatMap(OccurrencePlace::getPreds) }));
    return s.toSet()
}

private fun PetriNet.genTrans(
    s: Set<OccurrencePlace>,
    q: PriorityQueue<OccurrenceTransition>,
    res: UnfoldedPetriNet
) {
    if (this.transitions.none { t ->
        t.incomingArcs
            .map(PTArc::getSource)
            .containsAll(s.map(OccurrencePlace::getPlace))
    }) { // places are not subset of any transition's input
        return
    }
    val pr = predecessors(s)
    if (pr.any { t1 ->
        pr.any { t2 -> t1 !== t2 && t1.preds.any { it in t2.preds } }
    }) { // forward conflict between transitions (common input place)
        return
    }

    this.transitions
        .filter { t ->
            t.incomingArcs.map(PTArc::getSource).toHashSet() ==
                s.map(OccurrencePlace::getPlace).toHashSet()
        }
        .forEach { t ->
            val newTrans = OccurrenceTransition(t, s)
            res.transitions.add(newTrans)
            q.add(newTrans)
        }

    val minIdx = s.minOf { res.places.indexOf(it) }
    val notConcurrent = predecessors(s).flatMap(OccurrenceTransition::getPreds)
    res.places.indices
        .filter { it < minIdx }
        .map { res.places[it] }
        .filter { it.place !in s.map(OccurrencePlace::getPlace) }
        .filter { it !in notConcurrent }
        .forEach { p -> this.genTrans(HashSet(s).apply { add(p) }, q, res) }
}

private fun finalState(
    c: Set<OccurrenceTransition>,
    res: UnfoldedPetriNet
): Set<Place> {
    return res.places
        .filter { c.containsAll(it.preds) }
        .filter { it !in c.flatMap(OccurrenceTransition::getPreds) }
        .map(OccurrencePlace::getPlace)
        .toSet()
}

private fun isCutoffPoint(
    t: OccurrenceTransition,
    res: UnfoldedPetriNet,
    hashTable: MutableMap<Set<Place>, MutableList<OccurrenceTransition>>,
    initialState: Set<Place>
): Boolean {
    val c = localConfig(t)
    val s = finalState(c, res).let { fs ->
        if (fs == initialState) {
            return true
        }
        fs + t.trans.outgoingArcs.map(TPArc::getTarget)
    }
    val l = hashTable[s]
    if (l == null) {
        hashTable[s] = mutableListOf(t)
        return false
    }
    l.forEach { t2 ->
        val c2 = localConfig(t2)
        if (c2.size < c.size && s == finalState(c2, res)) {
            return true
        }
    }
    l.add(t)
    return false
}

fun PetriNet.unfold(placeLimit: Int): UnfoldedPetriNet {
    val res = UnfoldedPetriNet()
    val q = PriorityQueue<OccurrenceTransition> { t1, t2 ->
        localConfig(t1).size - localConfig(t2).size
    }
    val initialState = this.places.filter { it.initialMarking > 0 }

    // generate transitions for places in initial state (with no predecessors)
    initialState.forEach { p ->
        val newPlace = OccurrencePlace(p, setOf())
        res.places.add(newPlace)
        this.genTrans(setOf(newPlace), q, res)
    }

    /** maps final state to the smallest local configuration it belongs to */
    val hashTable = mutableMapOf<Set<Place>, MutableList<OccurrenceTransition>>()
    while (q.isNotEmpty()) {
        val t = q.poll()
        if (
//            res.places.size >= placeLimit
            isCutoffPoint(t, res, hashTable, initialState.toSet())
        ) {
            continue
        }
        t.trans.outgoingArcs
            .map(TPArc::getTarget)
            .forEach { p ->
                val newPlace = OccurrencePlace(p, setOf(t))
                res.places.add(newPlace)
                this.genTrans(setOf(newPlace), q, res)
            }
    }

    return res
}
