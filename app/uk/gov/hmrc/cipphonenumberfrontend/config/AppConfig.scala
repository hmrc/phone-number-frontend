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

package uk.gov.hmrc.cipphonenumberfrontend.config

import play.api.Configuration
import uk.gov.hmrc.play.bootstrap.config.ServicesConfig

import javax.inject.{Inject, Singleton}

trait AppConfig {
  def welshLanguageSupportEnabled: Boolean

  def proxyUrlProtocol: String
  def proxyUrlHost: String
  def proxyUrlPort: String
  def gatewayAuthToken: String

  def phoneNumberVerificationFrontendBaseUrl: String
  def phoneNumberVerificationBaseUrl: String
}

@Singleton
class AppConfigImpl @Inject() (config: Configuration, servicesConfig: ServicesConfig) extends AppConfig {

  val welshLanguageSupportEnabled: Boolean = config
    .getOptional[Boolean]("features.welsh-language-support")
    .getOrElse(false)

  lazy val proxyUrlProtocol: String =
    config.get[String]("microservice.services.cipphonenumber.protocol")

  lazy val proxyUrlHost: String =
    config.get[String]("microservice.services.cipphonenumber.host")

  lazy val proxyUrlPort: String =
    config.get[String]("microservice.services.cipphonenumber.port")

  lazy val gatewayAuthToken: String =
    config.get[String]("microservice.services.cipphonenumber.auth-token")

  def phoneNumberVerificationFrontendBaseUrl: String = servicesConfig.baseUrl("phone-number-verification-frontend")
  def phoneNumberVerificationBaseUrl: String         = servicesConfig.baseUrl("phone-number-verification")
}
