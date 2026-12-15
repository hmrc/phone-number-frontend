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

import org.apache.pekko.actor.ActorSystem
import org.apache.pekko.stream.Materializer
import play.api.mvc.*
import play.api.test.Helpers.stubPlayBodyParsers
import uk.gov.hmrc.cipphonenumberfrontend.TestData
import uk.gov.hmrc.cipphonenumberfrontend.models.IdentifierRequest

import javax.inject.Inject
import scala.concurrent.Future

class FakeAuthenticatedAction @Inject() extends AuthenticatedAction with TestData:

  private val actorSystem: ActorSystem = ActorSystem("fake-authenticated-action")

  private implicit val materializer: Materializer = Materializer.matFromSystem(actorSystem)

  override def parser: BodyParser[AnyContent] = stubPlayBodyParsers().anyContent

  override protected def executionContext: scala.concurrent.ExecutionContext = scala.concurrent.ExecutionContext.global

  override def invokeBlock[A](request: Request[A], block: IdentifierRequest[A] => Future[Result]): Future[Result] = {
    val fakeIdentifierRequest = IdentifierRequest(request, testCredentialId)
    block(fakeIdentifierRequest)
  }
