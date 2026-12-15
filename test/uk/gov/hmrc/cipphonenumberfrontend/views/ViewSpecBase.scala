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

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.scalatest.BeforeAndAfterAll
import play.api.i18n.{Lang, Messages, MessagesApi}
import play.api.test.FakeRequest
import play.api.{Application, Play}
import play.twirl.api.Html
import uk.gov.hmrc.cipphonenumberfrontend.BaseSpec

trait ViewSpecBase extends BaseSpec with BeforeAndAfterAll:

  lazy val app: Application = applicationBuilder().build()

  def messagesApi(app: Application): MessagesApi = app.injector.instanceOf[MessagesApi]

  def messages(app: Application): Messages = messagesApi(app).preferred(FakeRequest())

  def messages(app: Application, lang: Lang): Messages = messagesApi(app).preferred(Seq(lang))

  val english = Lang("en")
  
  val welsh = Lang("cy")
  
  override def beforeAll(): Unit = {
    super.beforeAll()
    Play.start(app)
  }

  override def afterAll(): Unit = {
    super.afterAll()
    Play.stop(app)
  }

  def asDocument(html: Html): Document = Jsoup.parse(html.toString())
