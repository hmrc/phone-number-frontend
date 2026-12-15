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

import org.scalactic.Prettifier.default
import org.scalatestplus.play.guice.GuiceOneServerPerSuite
import play.api.i18n.Messages
import play.api.mvc.*
import play.api.test.FakeRequest
import play.api.test.Helpers.{BAD_REQUEST, GET, NOT_FOUND, OK, POST, SEE_OTHER, contentAsString, defaultAwaitTimeout, status}
import uk.gov.hmrc.cipphonenumberfrontend.controllers.actions.{FakeAuthenticatedAction, FakeJourneyAction}
import uk.gov.hmrc.cipphonenumberfrontend.models.journey.EnterPhoneNumberForm
import uk.gov.hmrc.cipphonenumberfrontend.testOnly.views.html.UnderConstructionView
import uk.gov.hmrc.cipphonenumberfrontend.views.html.journey.{EnterPhoneNumberView, JourneyNotFoundView}
import uk.gov.hmrc.cipphonenumberfrontend.{BaseSpec, TestData}
import uk.gov.hmrc.play.bootstrap.tools.Stubs.stubMessagesControllerComponents

import scala.concurrent.Future

class JourneyControllerSpec extends BaseSpec with GuiceOneServerPerSuite with TestData:

  class Fixture {

    val stubMcc: MessagesControllerComponents = stubMessagesControllerComponents()

    val enterPhoneNumberView: EnterPhoneNumberView = app.injector.instanceOf[EnterPhoneNumberView]
    val journeyNotFoundView: JourneyNotFoundView = app.injector.instanceOf[JourneyNotFoundView]
    val underConstructionView: UnderConstructionView = app.injector.instanceOf[UnderConstructionView]

    def controller: JourneyController = new JourneyController(
      mcc                   = stubMcc,
      withAuth              = FakeAuthenticatedAction(),
      withJourney           = FakeJourneyAction(),
      enterPhoneNumberView  = enterPhoneNumberView,
      journeyNotFoundView   = journeyNotFoundView,
      underConstructionView = underConstructionView
    )

    implicit val messages: Messages = stubMcc.messagesApi.preferred(FakeRequest())
  }

  "GET /journey/:journeyId/enter-phone-number" should:

    "return 200 OK and render the enter phone number page" in new Fixture:
      val request: FakeRequest[AnyContentAsEmpty.type] = FakeRequest(GET, s"/journey/$testJourneyId/enter-phone-number")
      val result: Future[Result] = controller.enterPhoneNumber(testJourneyId)(request)

      status(result) shouldBe OK
      contentAsString(result) shouldBe enterPhoneNumberView(EnterPhoneNumberForm.form, testJourneyId, testJourneyMongoDocument.journeyConfig)(
        request,
        messages
      ).toString()

  "POST /journey/:journeyId/submit-phone-number" should:

    "return 200 OK and render the under construction page" in new Fixture:
      val request: FakeRequest[AnyContentAsFormUrlEncoded] = FakeRequest(POST, s"/journey/$testJourneyId/enter-phone-number")
        .withFormUrlEncodedBody("enter-phone-number" -> "07700900000")
      val result: Future[Result] = controller.submitPhoneNumber(testJourneyId)(request)

      status(result) shouldBe SEE_OTHER

    "return 400 Bad Request when form submission is invalid" in new Fixture:
      val request: FakeRequest[AnyContentAsFormUrlEncoded] = FakeRequest(POST, s"/journey/$testJourneyId/enter-phone-number")
        .withFormUrlEncodedBody("enter-phone-number" -> "")
      val result: Future[Result] = controller.submitPhoneNumber(testJourneyId)(request)

      status(result) shouldBe BAD_REQUEST

  "GET /journey/:journeyId/enter-verification-code" should:

    "return 200 OK and render the under construction page" in new Fixture:
      val request: FakeRequest[AnyContentAsEmpty.type] = FakeRequest(GET, s"/journey/$testJourneyId/enter-verification-code")
      val result: Future[Result] = controller.enterVerificationCode(testJourneyId)(request)

      status(result)          shouldBe OK
      contentAsString(result) shouldBe underConstructionView(testJourneyId, testJourneyMongoDocument.journeyConfig)(request, messages).toString()

  "GET /journey/:journeyId/journey-not-found" should:
    "return 200 OK and render the journey not found page" in new Fixture:
      val request: FakeRequest[AnyContentAsEmpty.type] = FakeRequest(GET, s"/journey/$testJourneyId/journey-not-found")
      val result: Future[Result] = controller.journeyNotFound(testJourneyId)(request)

      status(result)          shouldBe NOT_FOUND
      contentAsString(result) shouldBe journeyNotFoundView()(request, messages).toString()
