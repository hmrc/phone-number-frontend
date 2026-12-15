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

package uk.gov.hmrc.cipphonenumberfrontend.views

import play.api.data.Form
import play.api.data.Forms.{nonEmptyText, single, text}
import play.api.i18n.Messages
import uk.gov.hmrc.cipphonenumberfrontend.models.journey.{JourneyConfig, JourneyLabels, LanguageLabels}

class ViewUtilsSpec extends ViewSpecBase:

  private val baseConfig: JourneyConfig = testJourneyMongoDocument.journeyConfig

  private val configWithPageTitles: JourneyConfig =
    baseConfig.copy(
      labels = Some(
        JourneyLabels(
          en = Some(LanguageLabels(pageTitle = Some("English service title"))),
          cy = Some(LanguageLabels(pageTitle = Some("Welsh service title")))
        )
      )
    )

  private val validForm: Form[String] = Form(single("value" -> text))

  private val formWithFieldError: Form[String] =
    Form(single("value" -> nonEmptyText)).bind(Map("value" -> ""))

  private val formWithGlobalError: Form[String] =
    Form(single("value" -> text)).withGlobalError("error")

  "ViewUtils.title(form: Form[?], pageTitle: Option[String], journeyConfig: JourneyConfig)" should:

    "build a title using the supplied page title and English service title" in:
      implicit val englishMessages: Messages = messages(app, english)

      ViewUtils.title(validForm, Some("Enter phone number"), configWithPageTitles) shouldBe
        Some("Enter phone number - English service title")

    "build a title using Welsh labels when the current language is Welsh" in:
      implicit val welshMessages: Messages = messages(app, welsh)

      ViewUtils.title(validForm, Some("Rhowch rif ffôn"), configWithPageTitles) shouldBe
        Some("Rhowch rif ffôn - Welsh service title")

    "fall back to GOV.UK when labels are missing a page title" in:
      implicit val englishMessages: Messages = messages(app, english)

      ViewUtils.title(validForm, Some("Enter phone number"), baseConfig) shouldBe
        Some("Enter phone number - GOV.UK")

    "use an empty page title segment when no page title is supplied" in:
      implicit val englishMessages: Messages = messages(app, english)

      ViewUtils.title(validForm, None, baseConfig) shouldBe Some(" - GOV.UK")

    "prefix the title with the error message when the form has field errors" in:
      implicit val englishMessages: Messages = messages(app, english)

      ViewUtils.title(formWithFieldError, Some("Enter phone number"), configWithPageTitles) shouldBe
        Some("Error: Enter phone number - English service title")

    "prefix the title with the error message when the form has global errors" in:
      implicit val englishMessages: Messages = messages(app, english)

      ViewUtils.title(formWithGlobalError, Some("Enter phone number"), configWithPageTitles) shouldBe
        Some("Error: Enter phone number - English service title")

  "ViewUtils.title(pageTitle: String)" should:

    "build a title using the supplied page title and English service title" in:
      implicit val englishMessages: Messages = messages(app, english)

      ViewUtils.title("Enter phone number") shouldBe
        Some("Enter phone number - Phone number verification - GOV.UK")

    "build a title using the supplied page title and Welsh service title" in:
      implicit val welshMessages: Messages = messages(app, welsh)

      ViewUtils.title("Rhowch rif ffôn") shouldBe
        Some("Rhowch rif ffôn - Gwirio rhif ffôn - GOV.UK")