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

package uk.gov.hmrc.cipphonenumberfrontend.testOnly.services

import play.api.Logging
import play.api.libs.json.JsValue
import uk.gov.hmrc.cipphonenumberfrontend.models.HttpErrorResponse
import uk.gov.hmrc.cipphonenumberfrontend.testOnly.connectors.TestSetupPhoneNumberVerificationConnector
import uk.gov.hmrc.cipphonenumberfrontend.testOnly.models.InitJourneyResponse
import uk.gov.hmrc.http.HeaderCarrier

import javax.inject.Inject
import scala.concurrent.Future
import javax.inject.Singleton

@Singleton
class TestSetupService @Inject() (
  testSetupPhoneNumberVerificationConnector: TestSetupPhoneNumberVerificationConnector
) extends Logging:

  def initialiseJourney(jsonBody: JsValue)(implicit headerCarrier: HeaderCarrier): Future[InitJourneyResponse] = 
    testSetupPhoneNumberVerificationConnector.initialiseJourney(jsonBody)
