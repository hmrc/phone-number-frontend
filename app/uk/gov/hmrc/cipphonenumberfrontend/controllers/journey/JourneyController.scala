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
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.cipphonenumberfrontend.controllers.actions.JourneyAction
import uk.gov.hmrc.cipphonenumberfrontend.models.journey.EnterPhoneNumberForm
import uk.gov.hmrc.cipphonenumberfrontend.views.html.journey.EnterPhoneNumber
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController

import javax.inject.Inject

class JourneyController @Inject() (
                                    mcc: MessagesControllerComponents,
                                    withJourney: JourneyAction,
                                    enterPhoneNumber: EnterPhoneNumber
                                  ) extends FrontendController(mcc) with Logging:

  def enterPhoneNumber(journeyId: String): Action[AnyContent] = withJourney(journeyId) { implicit request =>
    implicit val messages: Messages = mcc.messagesApi.preferred(request)
    
    Ok(enterPhoneNumber(EnterPhoneNumberForm.form, journeyId, request.journeyMongoDocument.journeyConfig))
  }

  def submitPhoneNumber(journeyId: String): Action[AnyContent] = withJourney(journeyId) { implicit request =>
    implicit val messages: Messages = mcc.messagesApi.preferred(request)

    Ok(s"Submit phone number for journeyId: $journeyId is not implemented yet.")
    EnterPhoneNumberForm.form.bindFromRequest().fold(
      formWithErrors => BadRequest(enterPhoneNumber(formWithErrors, journeyId, request.journeyMongoDocument.journeyConfig)),
      formData => {
        // Here you would typically handle the submitted phone number, e.g., save it to a database or send it to another service.
        logger.info(s"Received phone number: ${formData.phoneNumber} for journeyId: $journeyId")
        Redirect(routes.JourneyController.enterPassCode(journeyId))
      }
    )
  }

  def enterPassCode(journeyId: String): Action[AnyContent] = Action { implicit request =>
    NotImplemented(s"Enter pass code page for journeyId: $journeyId is not implemented yet.")
  }
