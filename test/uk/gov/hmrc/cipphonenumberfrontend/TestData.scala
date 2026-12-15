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

package uk.gov.hmrc.cipphonenumberfrontend

import uk.gov.hmrc.cipphonenumberfrontend.models.journey.{JourneyLabels, JourneyMongoDocument, LanguageLabels}

trait TestData {

  val testCredentialId: String     = "test-credential-id"
  val testJourneyId: String        = "test-journey-id"
  val testJourneyUserAgent: String = "test-user-agent"

  val testJourneyMongoDocument: JourneyMongoDocument = JourneyMongoDocument(
    journeyId = testJourneyId,
    journeyUserAgent = testJourneyUserAgent,
    journeyConfig = uk.gov.hmrc.cipphonenumberfrontend.models.journey.JourneyConfig(
      credentialId = testCredentialId,
      options = uk.gov.hmrc.cipphonenumberfrontend.models.journey.JourneyOptions(
        serviceUrl = "",
        signOutUrl = "",
        timeoutUrl = "",
        accessibilityStatementUrl = "",
        completionUrl = "",
        displayHmrcBanner = Some(true),
        displayPhaseBanner = None,
        isWelshEnabled = Some(true),
        isBackLinkEnabled = Some(true)
      ),
      labels = Some(
        JourneyLabels(
          en = Some(
            LanguageLabels(
              serviceName = Some("English Service Name")
            )
          ),
          cy = Some(
            LanguageLabels(
              serviceName = Some("Welsh Service Name")
            )
          )
        )
      )
    )
  )
}
