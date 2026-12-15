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

package uk.gov.hmrc.cipphonenumberfrontend.models.journey

import play.api.data.Form
import play.api.data.Forms.{mapping, text}
import play.api.data.validation.{Constraint, Invalid, Valid}
import play.api.libs.json.{Json, OFormat}

case class EnterPhoneNumberForm(phoneNumber: String)

object EnterPhoneNumberForm {

  private val ukMobileNumberPattern = "^07\\d{9}$".r

  private def removeSpaces(phoneNumber: String): String = phoneNumber.replace(" ", "")

  private val validUkMobileNumber: Constraint[String] = Constraint("constraints.enter-phone-number") {
    value =>
      if (value.trim.isEmpty) {
        Invalid("enterPhoneNumber.error.required")
      } else if (
        !value.forall(
          character => character.isDigit || character == ' '
        )
      ) {
        Invalid("enterPhoneNumber.error.invalidCharacters")
      } else if (!ukMobileNumberPattern.pattern.matcher(removeSpaces(value)).matches()) {
        Invalid("enterPhoneNumber.error.invalidMobile")
      } else {
        Valid
      }
  }

  lazy val form: Form[EnterPhoneNumberForm] = Form(
    mapping(
      "enter-phone-number" -> text
        .verifying(validUkMobileNumber)
    )(EnterPhoneNumberForm.apply)(
      p => Some(p.phoneNumber)
    )
  )

  implicit val formats: OFormat[EnterPhoneNumberForm] = Json.format[EnterPhoneNumberForm]
}
