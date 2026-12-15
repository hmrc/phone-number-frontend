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

import play.api.Logging
import play.api.i18n.Messages
import play.api.mvc.*
import uk.gov.hmrc.cipphonenumberfrontend.controllers.actions.{AuthenticatedAction, JourneyAction, JourneyRequest}
import uk.gov.hmrc.cipphonenumberfrontend.models.journey.EnterPhoneNumberForm
import uk.gov.hmrc.cipphonenumberfrontend.testOnly.views.html.UnderConstructionView
import uk.gov.hmrc.cipphonenumberfrontend.views.html.journey.{EnterPhoneNumberView, JourneyNotFoundView}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController

import javax.inject.Inject
import scala.annotation.unused
import scala.concurrent.Future

class JourneyController @Inject() (
  mcc: MessagesControllerComponents,
  withAuth: AuthenticatedAction,
  withJourney: JourneyAction,
  enterPhoneNumberView: EnterPhoneNumberView,
  journeyNotFoundView: JourneyNotFoundView,
  underConstructionView: UnderConstructionView
) extends FrontendController(mcc)
    with Logging:

  private def authorisedWithJourney(journeyId: String): ActionBuilder[JourneyRequest, AnyContent] = withAuth.andThen(withJourney(journeyId))

  private given messages(using request: RequestHeader): Messages = mcc.messagesApi.preferred(request)

  def enterPhoneNumber(journeyId: String): Action[AnyContent] = authorisedWithJourney(journeyId) { implicit request =>
    Ok(enterPhoneNumberView(EnterPhoneNumberForm.form, journeyId, request.journeyMongoDocument.journeyConfig))
  }

  def submitPhoneNumber(journeyId: String): Action[AnyContent] = authorisedWithJourney(journeyId) { implicit request =>
    EnterPhoneNumberForm.form
      .bindFromRequest()
      .fold(
        formWithErrors => BadRequest(enterPhoneNumberView(formWithErrors, journeyId, request.journeyMongoDocument.journeyConfig)),
        formData => {
          // Here you would typically handle the submitted phone number, e.g., save it to a database or send it to another service.
          logger.info(s"Received phone number: ${formData.phoneNumber} for journeyId: $journeyId")
          Redirect(routes.JourneyController.enterVerificationCode(journeyId))
        }
      )
  }

  def enterVerificationCode(journeyId: String): Action[AnyContent] = authorisedWithJourney(journeyId) { implicit request =>
    Ok(underConstructionView(journeyId = journeyId, journeyConfig = request.journeyMongoDocument.journeyConfig))
  }

  def journeyNotFound(@unused journeyId: String): Action[AnyContent] = withAuth.async { implicit request =>
    Future.successful(NotFound(journeyNotFoundView()))
  }
