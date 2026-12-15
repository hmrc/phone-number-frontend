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

package uk.gov.hmrc.cipphonenumberfrontend.testOnly.connectors

import play.api.Logging
import play.api.libs.json.JsValue
import play.api.libs.ws.JsonBodyWritables.writeableOf_JsValue
import uk.gov.hmrc.cipphonenumberfrontend.config.AppConfig
import uk.gov.hmrc.cipphonenumberfrontend.testOnly.models.InitJourneyResponse
import uk.gov.hmrc.http.HttpReads.Implicits.*
import uk.gov.hmrc.http.client.HttpClientV2
import uk.gov.hmrc.http.{HeaderCarrier, StringContextOps, UpstreamErrorResponse}

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class TestSetupPhoneNumberVerificationConnector @Inject() (appConfig: AppConfig, http: HttpClientV2)(implicit executionContext: ExecutionContext)
    extends Logging:

  def initialiseJourney(jsonBody: JsValue)(implicit hc: HeaderCarrier): Future[InitJourneyResponse] = {
    http
      .post(url"${appConfig.phoneNumberVerificationBaseUrl}/phone-number-verification/journey/init")
      .withBody(jsonBody)
      .execute[InitJourneyResponse]
      .recover {
        case e: UpstreamErrorResponse =>
          logger.error(s"Failed with UpstreamErrorResponse, message: '${e.message}'")
          throw e
        case t: Throwable =>
          logger.error(
            s"Exception of type ${t.getClass.getSimpleName.stripSuffix("$")}, with message: '${t.getMessage}'"
          )
          throw t
      }
  }
