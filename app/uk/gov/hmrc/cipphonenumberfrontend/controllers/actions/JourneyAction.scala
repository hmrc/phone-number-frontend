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

import com.google.inject.ImplementedBy
import play.api.Logging
import play.api.mvc.*
import play.api.mvc.Results.*
import uk.gov.hmrc.cipphonenumberfrontend.connectors.PhoneVerificationConnector
import uk.gov.hmrc.cipphonenumberfrontend.models.IdentifierRequest
import uk.gov.hmrc.cipphonenumberfrontend.models.journey.JourneyMongoDocument
import uk.gov.hmrc.http.HeaderCarrier
import uk.gov.hmrc.play.http.HeaderCarrierConverter

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}

class JourneyRequest[A](
  val journeyMongoDocument: JourneyMongoDocument,
  val identifierRequest: IdentifierRequest[A]
) extends WrappedRequest[A](identifierRequest.request)

@ImplementedBy(classOf[JourneyActionImpl])
trait JourneyAction {
  def apply(journeyId: String): ActionRefiner[IdentifierRequest, JourneyRequest]
}

@Singleton
class JourneyActionImpl @Inject() (phoneVerificationConnector: PhoneVerificationConnector)(implicit ec: ExecutionContext)
    extends JourneyAction
    with Logging:

  override def apply(journeyId: String): ActionRefiner[IdentifierRequest, JourneyRequest] =
    new ActionRefiner[IdentifierRequest, JourneyRequest]:

      override protected def executionContext: ExecutionContext = ec

      override protected def refine[A](request: IdentifierRequest[A]): Future[Either[Result, JourneyRequest[A]]] =

        implicit val hc: HeaderCarrier = HeaderCarrierConverter.fromRequestAndSession(request, request.session)

        phoneVerificationConnector.getJourneyDetailsUrl(journeyId).transformWith {
          case Success(Some(journeyMongoDocument)) =>
            Future.successful(
              Right(new JourneyRequest(journeyMongoDocument, request))
            )
          case Success(None) =>
            Future.successful(
              Left(Redirect(uk.gov.hmrc.cipphonenumberfrontend.controllers.journey.routes.JourneyController.journeyNotFound(journeyId)))
            )
          case Failure(ex) =>
            logger.error(s"Failed to fetch journey details for journeyId: $journeyId", ex)
            Future.failed(ex)
        }
