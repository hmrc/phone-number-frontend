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
import play.api.libs.json.Json
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.cipphonenumberfrontend.testOnly.Constants
import uk.gov.hmrc.cipphonenumberfrontend.testOnly.forms.TestSetupForm
import uk.gov.hmrc.cipphonenumberfrontend.testOnly.services.TestSetupService
import uk.gov.hmrc.cipphonenumberfrontend.testOnly.views.html.TestSetupView
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class TestSetupController @Inject() (
  mcc: MessagesControllerComponents,
  service: TestSetupService,
  testSetupView: TestSetupView
)(implicit ec: ExecutionContext)
    extends FrontendController(mcc)
    with Logging
    with Constants {

  def show(): Action[AnyContent] = Action.async {
    implicit request =>
      Future.successful(Ok(testSetupView(TestSetupForm.form.fill(fullExampleJson))))
  }

  def submit(): Action[AnyContent] = Action.async {
    implicit request =>
      TestSetupForm.form
        .bindFromRequest()
        .fold(
          formWithErrors => Future.successful(BadRequest(testSetupView(formWithErrors))),
          jsonString => {
            val jsonBody = Json.parse(jsonString)

            service
              .initialiseJourney(jsonBody)
              .map {
                initModel =>
                  Redirect(initModel.startUrl)
              }
          }
        )
  }
}
