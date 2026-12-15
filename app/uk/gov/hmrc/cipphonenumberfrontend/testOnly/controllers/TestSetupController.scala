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

package uk.gov.hmrc.cipphonenumberfrontend.testOnly.controllers

import play.api.Logging
import play.api.i18n.Messages
import play.api.libs.json.Json
import play.api.mvc.*
import uk.gov.hmrc.cipphonenumberfrontend.controllers.actions.AuthenticatedAction
import uk.gov.hmrc.cipphonenumberfrontend.testOnly.Constants
import uk.gov.hmrc.cipphonenumberfrontend.testOnly.forms.TestSetupForm
import uk.gov.hmrc.cipphonenumberfrontend.testOnly.services.TestSetupService
import uk.gov.hmrc.cipphonenumberfrontend.testOnly.views.html.*
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class TestSetupController @Inject() (
  mcc: MessagesControllerComponents,
  authAction: AuthenticatedAction,
  testSetupService: TestSetupService,
  testSetupView: TestSetupView,
  timedOutView: TimedOutView,
  signOutView: SignOutView,
  accessibilityStatementView: AccessibilityStatementView,
  consumingServiceView: ConsumingServiceView
)(implicit ec: ExecutionContext)
    extends FrontendController(mcc)
    with Logging
    with Constants:

  private given messages(using request: RequestHeader): Messages = mcc.messagesApi.preferred(request)

  def show(): Action[AnyContent] = authAction.async { implicit request =>
    Future.successful(Ok(testSetupView(TestSetupForm.form.fill(fullExampleJson(request.credentialId)))))
  }

  def submit(): Action[AnyContent] = authAction.async { implicit request =>
    TestSetupForm.form
      .bindFromRequest()
      .fold(
        formWithErrors => Future.successful(BadRequest(testSetupView(formWithErrors))),
        jsonString => {
          val jsonBody = Json.parse(jsonString)

          testSetupService
            .initialiseJourney(jsonBody)
            .map { initModel =>
              Redirect(initModel.startUrl)
            }
        }
      )
  }

  def timeOut(): Action[AnyContent] = Action.async { implicit request =>
    Future.successful(Ok(timedOutView(testJourneyConfig)))
  }

  def signOut(): Action[AnyContent] = Action.async { implicit request =>
    Future.successful(Ok(signOutView(testJourneyConfig)))
  }

  def accessibilityStatement(): Action[AnyContent] = Action.async { implicit request =>
    Future.successful(Ok(accessibilityStatementView(testJourneyConfig)))
  }

  def consumingService(): Action[AnyContent] = Action.async { implicit request =>
    Future.successful(Ok(consumingServiceView(testJourneyConfig)))
  }
