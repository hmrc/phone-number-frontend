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

trait BaseSelectors {
  val welshToggleSelector                   = ".govuk-link.govuk-service-navigation__link"
  val serviceNavSelectorServiceNameSelector = ".govuk-service-navigation__service-name"
  val serviceNavSelectorHrefSelector        = ".govuk-service-navigation__service-name a"
  val signOutHrefSelector                   = ".hmrc-sign-out-nav a"
  val footerLinksSelector                   = ".govuk-footer__link"
  val hmrcBannerSelector                    = ".hmrc-banner"
  val phaseBannerSelector                   = ".govuk-phase-banner"
  val phaseBannerUrlSelector                = ".govuk-phase-banner__text a"
  val phaseBannerContentTextSelector        = ".govuk-phase-banner__content__tag"
  val contentBlockSelector                  = "#main-content"
  val pageTitleSelector                     = "title"

}

object BaseSelectors extends BaseSelectors
