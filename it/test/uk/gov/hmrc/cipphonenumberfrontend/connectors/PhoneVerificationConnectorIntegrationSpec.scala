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
import com.github.tomakehurst.wiremock.http.Fault
import org.scalatest.wordspec.AnyWordSpec
import play.api.Application
import play.api.http.HeaderNames
import play.api.http.Status.{INTERNAL_SERVER_ERROR, NOT_FOUND, OK}
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.libs.json.Json
import uk.gov.hmrc.cipphonenumberfrontend.TestData
import uk.gov.hmrc.http.{HeaderCarrier, UpstreamErrorResponse}
import uk.gov.hmrc.phonenumberinsights.BaseISpec

class PhoneVerificationConnectorIntegrationSpec extends BaseISpec with TestData:

  override def fakeApplication(): Application =
    GuiceApplicationBuilder()
      .configure(
        "microservice.services.phone-number-verification.protocol" -> "http",
        "microservice.services.phone-number-verification.host"     -> wireMockHost,
        "microservice.services.phone-number-verification.port"     -> wireMockPort
      )
      .build()

  private lazy val connector: PhoneVerificationConnector = app.injector.instanceOf(classOf[PhoneVerificationConnector])

  implicit private val hc: HeaderCarrier = HeaderCarrier()

  private def journeyUrl: String = s"/phone-number-verification/journey/$testJourneyId/details"

  "getJourneyDetailsUrl" should:
    "return the journey when it exists" in:
      stubFor(
        get(urlEqualTo(journeyUrl)).willReturn(
          aResponse()
            .withStatus(OK)
            .withHeader(HeaderNames.CONTENT_TYPE, "application/json")
            .withBody(Json.stringify(Json.toJson(testJourneyMongoDocument)))
        )
      )

      connector.getJourneyDetailsUrl(testJourneyId).futureValue shouldBe Some(testJourneyMongoDocument)

    "return None when the upstream responds with 404" in:
      stubFor(get(urlEqualTo(journeyUrl)).willReturn(aResponse().withStatus(NOT_FOUND)))

      connector.getJourneyDetailsUrl(testJourneyId).futureValue shouldBe None

    "propagate other upstream errors" in:
      stubFor(get(urlEqualTo(journeyUrl)).willReturn(aResponse().withStatus(INTERNAL_SERVER_ERROR)))

      val error = connector.getJourneyDetailsUrl(testJourneyId).failed.futureValue
      error                                                shouldBe a[UpstreamErrorResponse]
      error.asInstanceOf[UpstreamErrorResponse].statusCode shouldBe INTERNAL_SERVER_ERROR

    "propagate other exceptions" in:
      stubFor(get(urlEqualTo(journeyUrl)).willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)))

      val error = connector.getJourneyDetailsUrl(testJourneyId).failed.futureValue
      error shouldBe a[Exception]
