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

package uk.gov.hmrc.cipphonenumberfrontend.testOnly

import play.api.libs.json.Json
import uk.gov.hmrc.cipphonenumberfrontend.models.journey.*

trait Constants:

  val fullExampleJson: String = Json.prettyPrint(
    Json.toJson(
      JourneyConfig(
        credentialId = "1234567890",
        options = JourneyOptions(
          serviceUrl = "/phone-number-verification/test-only/test-service",
          signOutUrl = "/phone-number-verification/test-only/sign-out",
          accessibilityStatementUrl =
            "/phone-number-verification/test-only/accessibility",
          completionUrl =
            "/phone-number-verification/test-only/consuming-service",
          displayHmrcBanner = Some(true),
          displayPhaseBanner = Some("beta"),
          displayPhaseBannerUrl = Some("/phone-number-verification/test-only/phase-banner"),
          isWelshEnabled = Some(true),
          isBackLinkEnabled = Some(true)
        ),
        labels = Some(
          JourneyLabels(
            en = Some(
              LanguageLabels(
                pageTitle = Some("English test page title"),
                serviceName = Some("English test service name")
              )
            ),
            cy = Some(
              LanguageLabels(
                pageTitle = Some("Welsh test page title"),
                serviceName = Some("Welsh test service name")
              )
            )
          )
        ),
        phoneNumberToVerify = None
      )
    )
  )
