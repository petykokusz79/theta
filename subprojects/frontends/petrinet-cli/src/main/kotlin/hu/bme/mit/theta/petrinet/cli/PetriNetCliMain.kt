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

package hu.bme.mit.theta.petrinet.cli

import hu.bme.mit.theta.analysis.EmptyCex
import hu.bme.mit.theta.analysis.algorithm.EmptyProof
import hu.bme.mit.theta.analysis.algorithm.SafetyResult
import hu.bme.mit.theta.frontend.petrinet.model.deadPlaces
import hu.bme.mit.theta.frontend.petrinet.model.deadlock
import hu.bme.mit.theta.frontend.petrinet.pnml.XMLPnmlToPetrinet

fun main(args: Array<String>) {
    val petriNet = XMLPnmlToPetrinet.parse(args[0], "")
    when (args[1]) {
        "dead-places" -> {
            println(
                if (petriNet.deadPlaces().isEmpty()) {
                    SafetyResult.safe<EmptyProof, EmptyCex>(EmptyProof.getInstance())
                }
                else {
                    SafetyResult.unsafe<EmptyProof, EmptyCex>(
                        EmptyCex.getInstance(),
                        EmptyProof.getInstance()
                    )
                }
            )
        }
        "dead-transitions" -> {
            println(
                if (petriNet.deadPlaces().isEmpty()) {
                    SafetyResult.safe<EmptyProof, EmptyCex>(EmptyProof.getInstance())
                }
                else {
                    SafetyResult.unsafe<EmptyProof, EmptyCex>(
                        EmptyCex.getInstance(),
                        EmptyProof.getInstance()
                    )
                }
            )
        }
        "deadlock" -> {
            println(
                if (petriNet.deadlock() == null) {
                    SafetyResult.safe<EmptyProof, EmptyCex>(EmptyProof.getInstance())
                }
                else {
                    SafetyResult.unsafe<EmptyProof, EmptyCex>(
                        EmptyCex.getInstance(),
                        EmptyProof.getInstance()
                    )
                }
            )

        }
        else -> throw IllegalArgumentException()
    }
}
