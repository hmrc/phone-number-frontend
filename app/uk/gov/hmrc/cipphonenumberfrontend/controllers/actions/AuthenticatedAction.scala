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

import com.google.inject.{ImplementedBy, Singleton}
import play.api.Logging
import play.api.mvc.*
import play.api.mvc.Results.Redirect
import uk.gov.hmrc.auth.core.retrieve.v2.Retrievals
import uk.gov.hmrc.auth.core.{AuthConnector, AuthorisedFunctions, NoActiveSession}
import uk.gov.hmrc.cipphonenumberfrontend.config.AppConfig
import uk.gov.hmrc.cipphonenumberfrontend.models.IdentifierRequest
import uk.gov.hmrc.http.{HeaderCarrier, UnauthorizedException}
import uk.gov.hmrc.play.http.HeaderCarrierConverter

import java.net.URI
import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

@ImplementedBy(classOf[AuthenticatedActionImpl])
trait AuthenticatedAction extends ActionBuilder[IdentifierRequest, AnyContent] with ActionFunction[Request, IdentifierRequest]

@Singleton
class AuthenticatedActionImpl @Inject() (
  override val authConnector: AuthConnector,
  appConfig: AppConfig,
  val parser: BodyParsers.Default
)(implicit val executionContext: ExecutionContext)
    extends AuthenticatedAction
    with Logging
    with AuthorisedFunctions:

  private def continuePathFrom(request: Request[?]): String = {
    val path = Option(URI.create(request.uri).getRawPath).filter(_.nonEmpty).getOrElse("/")
    appConfig.frontendPrefixUrl + path
  }

  override def invokeBlock[A](request: Request[A], block: IdentifierRequest[A] => Future[Result]): Future[Result] = {

    implicit val hc: HeaderCarrier = HeaderCarrierConverter.fromRequestAndSession(request, request.session)

    authorised().retrieve(Retrievals.credentials) {
      _.map { credentials =>
        block(IdentifierRequest(request, credentials.providerId))
      }.getOrElse(throw new UnauthorizedException("Unable to retrieve credentials"))
    } recover {
      case _: NoActiveSession =>
        Redirect(appConfig.signInUrl, Map("continue" -> Seq(continuePathFrom(request))))
      case _: Throwable =>
        Redirect(appConfig.signInUrl, Map("continue" -> Seq(continuePathFrom(request))))
    }
  }
