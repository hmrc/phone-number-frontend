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

package uk.gov.hmrc.cipphonenumberfrontend.controllers.journey

import org.scalatest.wordspec.AnyWordSpec
import play.api.http.Status
import play.api.mvc.Result
import play.api.test.Helpers.*
import play.api.test.{FakeRequest, Helpers}
import uk.gov.hmrc.cipphonenumberfrontend.BaseSpec

import scala.concurrent.Future

class JourneyControllerSpec
    extends BaseSpec:

  "GET /journey/:journeyId/enter-phone-number" should {
    "return 501 Not Implemented" in new SetUp {
      val result: Future[Result] = controller.enterPhoneNumber(journeyId)(fakeRequest)
      status(result) shouldBe Status.NOT_IMPLEMENTED
    }

    "include the journeyId in the response body" in new SetUp {
      val result: Future[Result] = controller.enterPhoneNumber(journeyId)(fakeRequest)
      contentAsString(result) should include(journeyId)
    }

    "handle an empty journeyId" in new SetUp {
      val result: Future[Result] = controller.enterPhoneNumber("")(fakeRequest)
      status(result) shouldBe Status.NOT_IMPLEMENTED
      contentAsString(result) should include("journeyId:")
    }

    "handle a journeyId containing special characters" in new SetUp {
      val specialJourneyId = "abc-123_!@#"
      val result: Future[Result] = controller.enterPhoneNumber(specialJourneyId)(fakeRequest)
      status(result) shouldBe Status.NOT_IMPLEMENTED
      contentAsString(result) should include(specialJourneyId)
    }
  }

  "GET /journey/:journeyId/enter-passcode" should {
    "return 501 Not Implemented" in new SetUp {
      val result: Future[Result] = controller.enterPassCode(journeyId)(fakeRequest)
      status(result) shouldBe Status.NOT_IMPLEMENTED
    }

    "include the journeyId in the response body" in new SetUp {
      val result: Future[Result] = controller.enterPassCode(journeyId)(fakeRequest)
      contentAsString(result) should include(journeyId)
    }

    "handle an empty journeyId" in new SetUp {
      val result: Future[Result] = controller.enterPassCode("")(fakeRequest)
      status(result) shouldBe Status.NOT_IMPLEMENTED
      contentAsString(result) should include("journeyId:")
    }

    "handle a journeyId containing special characters" in new SetUp {
      val specialJourneyId = "abc-123_!@#"
      val result: Future[Result] = controller.enterPassCode(specialJourneyId)(fakeRequest)
      status(result) shouldBe Status.NOT_IMPLEMENTED
      contentAsString(result) should include(specialJourneyId)
    }
  }

  trait SetUp {
    protected val journeyId    = "journey-id-1"
    protected val fakeRequest  = FakeRequest()
    protected val controller   = new JourneyController(Helpers.stubMessagesControllerComponents())
  }

