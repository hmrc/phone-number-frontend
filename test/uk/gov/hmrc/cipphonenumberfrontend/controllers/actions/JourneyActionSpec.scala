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

import play.api.http.Status
import play.api.mvc.{AnyContentAsEmpty, Results}
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.cipphonenumberfrontend.BaseSpec
import uk.gov.hmrc.cipphonenumberfrontend.connectors.MockPhoneVerificationConnector
import uk.gov.hmrc.cipphonenumberfrontend.models.IdentifierRequest

import scala.concurrent.Future

class JourneyActionSpec extends BaseSpec with MockPhoneVerificationConnector:

  private val action = new JourneyActionImpl(
    phoneVerificationConnector = mockPhoneVerificationConnector
  )

  def fakeRequest(journeyId: String): FakeRequest[AnyContentAsEmpty.type] =
    FakeRequest("GET", s"/journey/$journeyId/enter-phone-number")

  "JourneyAction" should:

    "return a JourneyRequest with the correct journeyId and journeyMongoDocument" in:
      MockPhoneVerificationConnector.getJourneyDetailsUrl(testJourneyId)(Future.successful(Some(testJourneyMongoDocument)))
      val identifierRequest = IdentifierRequest(fakeRequest(testJourneyId), "test-user-id")
      val result = action(testJourneyId).invokeBlock(identifierRequest, _ => Future.successful(Results.Ok("")))

      status(result) shouldBe Status.OK

    "return SEE_OTHER when the journey does not exist" in:
      MockPhoneVerificationConnector.getJourneyDetailsUrl(testJourneyId)(Future.successful(None))
      val identifierRequest = IdentifierRequest(fakeRequest(testJourneyId), "test-user-id")
      val result = action(testJourneyId).invokeBlock(identifierRequest, _ => Future.successful(Results.Ok("")))

      status(result) shouldBe Status.SEE_OTHER
      redirectLocation(result) shouldBe Some(s"/phone-number-verification/journey/$testJourneyId/journey-not-found")

    "propagate connector failures" in:
      val error = new RuntimeException("Connector failure")
      MockPhoneVerificationConnector.getJourneyDetailsUrl(testJourneyId)(Future.failed(error))
      val identifierRequest = IdentifierRequest(fakeRequest(testJourneyId), "test-user-id")
      val result = action(testJourneyId).invokeBlock(identifierRequest, _ => Future.successful(Results.Ok("")))

      await(result.failed) shouldBe error
