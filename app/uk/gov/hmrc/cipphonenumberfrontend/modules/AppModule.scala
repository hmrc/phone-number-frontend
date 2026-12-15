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

package uk.gov.hmrc.cipphonenumberfrontend.modules

import com.google.inject.AbstractModule
import play.api.Logging
import uk.gov.hmrc.cipphonenumberfrontend.config.{AppConfig, AppConfigImpl}
import uk.gov.hmrc.cipphonenumberfrontend.controllers.actions.{AuthenticatedAction, AuthenticatedActionImpl}

class AppModule extends AbstractModule with Logging {

  override def configure(): Unit =
    bind(classOf[AppConfig]).to(classOf[AppConfigImpl]).asEagerSingleton()
    bind(classOf[AuthenticatedAction]).to(classOf[AuthenticatedActionImpl]).asEagerSingleton()
}
