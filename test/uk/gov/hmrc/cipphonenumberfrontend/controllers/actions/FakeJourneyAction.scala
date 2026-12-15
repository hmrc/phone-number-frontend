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

import play.api.mvc.*
import uk.gov.hmrc.cipphonenumberfrontend.connectors.MockPhoneVerificationConnector
import uk.gov.hmrc.cipphonenumberfrontend.models.journey.JourneyMongoDocument

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class FakeJourneyAction @Inject(parsers: PlayBodyParsers) extends JourneyAction {

  override def apply(journeyId: String): ActionBuilder[JourneyRequest, AnyContent] =
    new ActionBuilder[JourneyRequest, AnyContent] {

      override def parser: BodyParser[AnyContent] = parsers.anyContent

      override def executionContext: ExecutionContext = scala.concurrent.ExecutionContext.global

      override def invokeBlock[A](request: Request[A], block: JourneyRequest[A] => Future[Result]): Future[Result] = {
        val fakeJourneyMongoDocument = JourneyMongoDocument(
          journeyId = journeyId,
          journeyUserAgent = "test-user-agent",
          journeyConfig = uk.gov.hmrc.cipphonenumberfrontend.models.journey.JourneyConfig(
            credentialId = "test-credential-id",
            options = uk.gov.hmrc.cipphonenumberfrontend.models.journey.JourneyOptions(
              serviceUrl = "",
              signOutUrl = "",
              accessibilityStatementUrl = "",
              completionUrl = "",
              displayHmrcBanner = Some(true),
              displayPhaseBanner = None,
              isWelshEnabled = Some(true),
              isBackLinkEnabled = Some(true)
            ),
            labels = None
          )
        )
        block(new JourneyRequest(fakeJourneyMongoDocument, request))
      }
    }

}
