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

package uk.gov.hmrc.cipphonenumberfrontend.controllers.actions

import play.api.http.Status
import play.api.mvc.{BodyParsers, Results}
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.auth.core.MissingBearerToken
import uk.gov.hmrc.auth.core.retrieve.Credentials
import uk.gov.hmrc.cipphonenumberfrontend.BaseSpec
import uk.gov.hmrc.cipphonenumberfrontend.config.MockAppConfig
import uk.gov.hmrc.cipphonenumberfrontend.connectors.MockAuthConnector
import uk.gov.hmrc.http.UnauthorizedException

import scala.concurrent.Future

class AuthenticatedActionSpec extends BaseSpec with MockAuthConnector with MockAppConfig:

  private val action = new AuthenticatedActionImpl(
    authConnector = mockAuthConnector,
    appConfig     = mockAppConfig,
    parser        = new BodyParsers.Default()
  )

  "AuthenticatedAction" should:

    "return the result of the block when credentials are retrieved" in:
      val providerId = "credential123456"

      MockAuthConnector.authorise()(Future.successful(Some(Credentials(providerId, "GovernmentGateway"))))

      val request = FakeRequest("GET", "/journey/test-journey-id/enter-phone-number")

      val result = action.invokeBlock(request, identifierRequest => Future.successful(Results.Ok(identifierRequest.credentialId)))

      status(result)          shouldBe Status.OK
      contentAsString(result) shouldBe providerId

    "redirect to the login page when there is no active session" in:
      MockAppConfig.loginUrl("http://localhost:9949/auth-login-stub/gg-sign-in")
      MockAppConfig.frontendPrefixUrl("http://localhost:6080")
      MockAuthConnector.authorise()(Future.failed(MissingBearerToken()))

      val request = FakeRequest("GET", "/journey/test-journey-id/enter-phone-number")

      val result = action.invokeBlock(request, _ => Future.successful(Results.Ok("should not be called")))

      status(result) shouldBe Status.SEE_OTHER
      redirectLocation(
        result
      ).value shouldBe "http://localhost:9949/auth-login-stub/gg-sign-in?continue=http%3A%2F%2Flocalhost%3A6080%2Fjourney%2Ftest-journey-id%2Fenter-phone-number"

    "redirect to the login page when credentials cannot be retrieved" in:
      MockAppConfig.loginUrl("http://localhost:9949/auth-login-stub/gg-sign-in")
      MockAppConfig.frontendPrefixUrl("http://localhost:6080")
      MockAuthConnector.authorise()(Future.successful(None))

      val request = FakeRequest("GET", "/journey/test-journey-id/enter-phone-number")

      val result = action.invokeBlock(request, _ => Future.successful(Results.Ok("should not be called")))

      status(result) shouldBe Status.SEE_OTHER
      redirectLocation(
        result
      ).value shouldBe "http://localhost:9949/auth-login-stub/gg-sign-in?continue=http%3A%2F%2Flocalhost%3A6080%2Fjourney%2Ftest-journey-id%2Fenter-phone-number"

    "redirect to the login page when authorisation fails for any other reason" in:
      MockAppConfig.loginUrl("http://localhost:9949/auth-login-stub/gg-sign-in")
      MockAppConfig.frontendPrefixUrl("http://localhost:6080")
      MockAuthConnector.authorise()(Future.failed(UnauthorizedException("boom")))

      val request = FakeRequest("GET", "/journey/test-journey-id/enter-phone-number")

      val result = action.invokeBlock(request, _ => Future.successful(Results.Ok("should not be called")))

      status(result) shouldBe Status.SEE_OTHER
      redirectLocation(
        result
      ).value shouldBe "http://localhost:9949/auth-login-stub/gg-sign-in?continue=http%3A%2F%2Flocalhost%3A6080%2Fjourney%2Ftest-journey-id%2Fenter-phone-number"
 