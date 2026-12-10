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

interface LES<S, E, A> {
    val events: MutableSet<E>

    fun lessThan(a: E, b: E): Boolean

    fun conflicting(a: E, b: E): Boolean

    fun label(event: E): A
}

data class PetriNetEvent(
    val t: OccurrenceTransition,
    val history: Set<PetriNetEvent>
)

class PetriNetLES(
    petriNet: PetriNet
): LES<Set<Place>, PetriNetEvent, Transition> {
    val unfolding: UnfoldedPetriNet = petriNet.unfold(0)
    override val events: MutableSet<PetriNetEvent> = mutableSetOf()
    val occurrencePlaces: MutableSet<OccurrencePlace> = unfolding
        .places
        .toMutableSet()

    fun addEvent(t: OccurrenceTransition): PetriNetEvent {
        val e: PetriNetEvent? = events.find { it.t == t }
        if (e != null) {
            return e
        }
        val history = mutableSetOf<PetriNetEvent>()
        localConfig(t)
            .filter { it != t }
            .forEach { history.add(addEvent(it)) }
        return PetriNetEvent(t, history).also { events.add(it) }
    }

    init {
        unfolding.transitions.forEach { addEvent(it) }
    }

    override fun lessThan(a: PetriNetEvent, b: PetriNetEvent): Boolean {
        return a in b.history
    }

    override fun conflicting(a: PetriNetEvent, b: PetriNetEvent): Boolean {
        val aPreds = a.history.toMutableSet()
        @Suppress("ControlFlowWithEmptyBody")
        while (aPreds.addAll(aPreds.flatMap { it.history }));
        val bPreds = b.history.toMutableSet()
        @Suppress("ControlFlowWithEmptyBody")
        while (bPreds.addAll(bPreds.flatMap { it.history }));
        return bPreds
            .flatMap { it.t.preds.filterNotNull() }
            .any { place ->
                place in aPreds.flatMap { it.t.preds.filterNotNull() }
            }
    }

    override fun label(event: PetriNetEvent): Transition = event.t.trans
}
