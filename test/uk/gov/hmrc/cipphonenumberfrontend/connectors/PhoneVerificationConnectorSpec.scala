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

package uk.gov.hmrc.cipphonenumberfrontend.connectors

import com.github.tomakehurst.wiremock.client.WireMock.*
import org.mockito.Mockito.when
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.mockito.MockitoSugar
import play.api.http.Status.{INTERNAL_SERVER_ERROR, NOT_FOUND, OK}
import play.api.libs.json.Json
import play.api.test.Helpers.{await, defaultAwaitTimeout}
import uk.gov.hmrc.cipphonenumberfrontend.TestData
import uk.gov.hmrc.cipphonenumberfrontend.config.AppConfig
import uk.gov.hmrc.http.test.{HttpClientV2Support, WireMockSupport}
import uk.gov.hmrc.http.{HeaderCarrier, UpstreamErrorResponse}

import scala.concurrent.ExecutionContext.Implicits.global

class PhoneVerificationConnectorSpec
    extends AnyWordSpec
    with Matchers
    with ScalaFutures
    with MockitoSugar
    with TestData
    with WireMockSupport
    with HttpClientV2Support:

  implicit private val hc: HeaderCarrier = HeaderCarrier()

  private def connector: PhoneVerificationConnector = {
    val config = mock[AppConfig]
    when(config.phoneNumberVerificationBaseUrl).thenReturn(s"http://$wireMockHost:$wireMockPort")
    new PhoneVerificationConnector(httpClientV2, config)
  }

  private def journeyUrl: String = s"/phone-number-verification/journey/$testJourneyId/details"

  "getJourneyDetailsUrl" should:
    "return the journey when it exists" in:
      stubFor(
        get(urlEqualTo(journeyUrl)).willReturn(
          aResponse()
            .withStatus(OK)
            .withHeader("Content-Type", "application/json")
            .withBody(Json.stringify(Json.toJson(testJourneyMongoDocument)))
        )
      )

      await(connector.getJourneyDetailsUrl(testJourneyId)) shouldBe Some(testJourneyMongoDocument)

    "return None when the upstream responds with 404" in:
      stubFor(get(urlEqualTo(journeyUrl)).willReturn(aResponse().withStatus(NOT_FOUND)))

      await(connector.getJourneyDetailsUrl(testJourneyId)) shouldBe None

    "propagate other upstream errors" in:
      stubFor(get(urlEqualTo(journeyUrl)).willReturn(aResponse().withStatus(INTERNAL_SERVER_ERROR)))

      val error = await(connector.getJourneyDetailsUrl(testJourneyId).failed)
      error                                                shouldBe a[UpstreamErrorResponse]
      error.asInstanceOf[UpstreamErrorResponse].statusCode shouldBe INTERNAL_SERVER_ERROR
