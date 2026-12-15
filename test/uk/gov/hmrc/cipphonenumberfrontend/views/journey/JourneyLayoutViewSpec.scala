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

package uk.gov.hmrc.cipphonenumberfrontend.views.journey

import org.jsoup.nodes.Document
import play.api.i18n.Lang
import play.api.test.FakeRequest
import play.twirl.api.Html
import uk.gov.hmrc.cipphonenumberfrontend.TestData
import uk.gov.hmrc.cipphonenumberfrontend.models.journey.JourneyConfig
import uk.gov.hmrc.cipphonenumberfrontend.views.html.journey.JourneyLayout
import uk.gov.hmrc.cipphonenumberfrontend.views.{BaseSelectors, ViewSpecBase}

class JourneyLayoutViewSpec extends ViewSpecBase with TestData:

  object Selectors extends BaseSelectors

  private lazy val template: JourneyLayout = app.injector.instanceOf[JourneyLayout]

  private val journeyConfig = testJourneyMongoDocument.journeyConfig
  private val contentBlock = Html("<p>Test Content Block</p>")

  private def render(pageTitle: Option[String] = None, config: JourneyConfig, lang: Lang = english): Document =
    asDocument(template(pageTitle = pageTitle, journeyConfig = config)(contentBlock)(FakeRequest(), messages(app, lang)))

  private def configWithWelshEnabled(enabled: Boolean): JourneyConfig =
    journeyConfig.copy(options = journeyConfig.options.copy(isWelshEnabled = Some(enabled)))

  private def configWithBackLinkEnabled(enabled: Boolean): JourneyConfig =
    journeyConfig.copy(options = journeyConfig.options.copy(isBackLinkEnabled = Some(enabled)))

  private def configWithServiceUrl(url: String): JourneyConfig =
    journeyConfig.copy(options = journeyConfig.options.copy(serviceUrl = url))

  private def configWithSignOutUrl(url: String): JourneyConfig =
    journeyConfig.copy(options = journeyConfig.options.copy(signOutUrl = url))

  private def configWithAccessibilityStatementUrl(url: String): JourneyConfig =
    journeyConfig.copy(options = journeyConfig.options.copy(accessibilityStatementUrl = url))

  private def configWithHmrcBanner(enabled: Boolean): JourneyConfig =
    journeyConfig.copy(options = journeyConfig.options.copy(displayHmrcBanner = Some(enabled)))

  private def configWithPhaseBanner(phase: Option[String], url: Option[String] = None): JourneyConfig =
    journeyConfig.copy(options = journeyConfig.options.copy(displayPhaseBanner = phase, displayPhaseBannerUrl = url))

  private def assertServiceNavForLanguage(lang: Lang, expectedServiceName: String): Unit = {
    implicit val doc: Document = render(config = journeyConfig, lang)
    doc.select(Selectors.serviceNavSelectorServiceNameSelector).first().text().contains(expectedServiceName)
    ()
  }

  "JourneyLayout" when:

    "in English" should:
      "render the service navigation from the journey config" in:
        val serviceNameEn = journeyConfig.labels.get.en.get.serviceName.getOrElse(fail("No English service name found in journey config"))
        assertServiceNavForLanguage(english, serviceNameEn)

    "in Welsh" should:
      "render the service navigation from the journey config" in:
        val serviceNameCy = journeyConfig.labels.get.cy.get.serviceName.getOrElse(fail("No Welsh service name found in journey config"))
        assertServiceNavForLanguage(welsh, serviceNameCy)

    "welsh is enabled" should:
      "render the welsh toggle" in:
        implicit val doc: Document = render(config = configWithWelshEnabled(enabled = true))
        doc.select(Selectors.welshToggleSelector).text() should include("CYM")

    "welsh is disabled" should:
      "not render the welsh toggle" in:
        implicit val doc: Document = render(config = configWithWelshEnabled(enabled = false))
        doc.select(Selectors.welshToggleSelector).size() shouldBe 0

    "back link is enabled" should:
      "render the back link " in:
        implicit val doc: Document = render(config = configWithBackLinkEnabled(enabled = true))
        doc.select(".govuk-back-link").size() shouldBe 1

    "back link is disabled" should:
      "not render the back link " in:
        implicit val doc: Document = render(config = configWithBackLinkEnabled(enabled = false))
        doc.select(".govuk-back-link").size() shouldBe 0

    "service URL's" should:
      "render the serviceUrl from the journey config" in:
        implicit val doc: Document = render(config = configWithServiceUrl("https://www.gov.uk/service"))
        doc.select(Selectors.serviceNavSelectorHrefSelector).first().attr("href") shouldBe "https://www.gov.uk/service"

      "render the signoutUrl from the journey config" in:
        implicit val doc: Document = render(config = configWithSignOutUrl("https://www.gov.uk/signout"))
        doc.select(Selectors.signOutHrefSelector).first().attr("href") shouldBe "https://www.gov.uk/signout"

      "render the accessibilityStatementUrl from the journey config" in:
        implicit val doc: Document = render(config = configWithAccessibilityStatementUrl("https://www.gov.uk/accessibility-statement"))
        doc.select(Selectors.footerLinksSelector).get(1).attr("href") shouldBe "https://www.gov.uk/accessibility-statement"

    "banners" should:
      "render the HMRC banner when displayHmrcBanner is true" in:
        implicit val doc: Document = render(config = configWithHmrcBanner(enabled = true))
        doc.select(Selectors.hmrcBannerSelector).size() shouldBe 1

      "not render the HMRC banner when displayHmrcBanner is false" in:
        implicit val doc: Document = render(config = configWithHmrcBanner(enabled = false))
        doc.select(Selectors.hmrcBannerSelector).size() shouldBe 0

      "render the alpha phase banner when displayPhaseBanner is set" in:
        implicit val doc: Document = render(config = configWithPhaseBanner(Some("alpha")))
        doc.select(Selectors.phaseBannerSelector).size()            shouldBe 1
        doc.select(Selectors.phaseBannerContentTextSelector).text() shouldBe "Alpha"

      "render the beta phase banner when displayPhaseBanner is set and no displayPhaseBannerUrl" in:
        implicit val doc: Document = render(config = configWithPhaseBanner(Some("beta"), None))
        doc.select(Selectors.phaseBannerSelector).size()            shouldBe 1
        doc.select(Selectors.phaseBannerContentTextSelector).text() shouldBe "Beta"

      "render the beta phase banner when displayPhaseBanner is set and displayPhaseBannerUrl" in:
        implicit val doc: Document = render(config = configWithPhaseBanner(Some("beta"), Some("https://www.gov.uk/phase-banner")))
        doc.select(Selectors.phaseBannerSelector).size()            shouldBe 1
        doc.select(Selectors.phaseBannerContentTextSelector).text() shouldBe "Beta"
        doc.select(Selectors.phaseBannerUrlSelector).attr("href")   shouldBe "https://www.gov.uk/phase-banner"

      "not render the phase banner when displayPhaseBanner is not set" in:
        implicit val doc: Document = render(config = configWithPhaseBanner(None))
        doc.select(Selectors.phaseBannerSelector).size() shouldBe 0

    "renders the page title when supplied" in:
      implicit val doc: Document = render(pageTitle = Some("Test Page Title"), journeyConfig)
      doc.select(Selectors.pageTitleSelector).text() should include("Test Page Title")

    "renders the default page title when not supplied" in:
      implicit val doc: Document = render(pageTitle = None, journeyConfig)
      doc.select(Selectors.pageTitleSelector).text() should include("GOV.UK - The best place to find government services and information")

    "renders the content block passed to the journey layout view" in:
      implicit val doc: Document = render(config = journeyConfig)
      doc.select(Selectors.contentBlockSelector).html() should include("<p>Test Content Block</p>")
