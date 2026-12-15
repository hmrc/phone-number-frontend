/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.cipphonenumberfrontend.controllers.actions

import play.api.mvc.*
import uk.gov.hmrc.cipphonenumberfrontend.TestData
import uk.gov.hmrc.cipphonenumberfrontend.models.IdentifierRequest

import javax.inject.Inject
import scala.concurrent.Future

class FakeJourneyAction @Inject() () extends JourneyAction with TestData:

  override def apply(journeyId: String): ActionRefiner[IdentifierRequest, JourneyRequest] =
    new ActionRefiner[IdentifierRequest, JourneyRequest] {

      override protected def executionContext: scala.concurrent.ExecutionContext = scala.concurrent.ExecutionContext.global

      override protected def refine[A](request: IdentifierRequest[A]): Future[Either[Result, JourneyRequest[A]]] = {
        val fakeJourneyMongoDocument = testJourneyMongoDocument
        Future.successful(Right(new JourneyRequest(fakeJourneyMongoDocument, request)))
      }
    }
