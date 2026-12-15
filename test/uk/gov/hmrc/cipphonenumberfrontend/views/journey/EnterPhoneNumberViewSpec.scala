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
import uk.gov.hmrc.cipphonenumberfrontend.TestData
import uk.gov.hmrc.cipphonenumberfrontend.models.journey.{EnterPhoneNumberForm, JourneyConfig}
import uk.gov.hmrc.cipphonenumberfrontend.views.html.journey.EnterPhoneNumber
import uk.gov.hmrc.cipphonenumberfrontend.views.{BaseSelectors, ViewSpecBase}

class EnterPhoneNumberViewSpec
  extends ViewSpecBase
    with TestData:

  object Selectors extends BaseSelectors

  private lazy val template: EnterPhoneNumber = app.injector.instanceOf[EnterPhoneNumber]
  
  private val journeyConfig: JourneyConfig = testJourneyMongoDocument.journeyConfig


  private def render(journeyId: String = testJourneyId, config: JourneyConfig = journeyConfig, lang: Lang = english): Document =
    asDocument(template(EnterPhoneNumberForm.form, journeyId, config)(FakeRequest(), messages(app, lang)))
  
  "EnterPhoneNumber" should {
    implicit val doc: Document = render()
    
    println(doc)
  }