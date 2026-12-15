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

import uk.gov.hmrc.cipphonenumberfrontend.BaseSpec

class EnterPhoneNumberFormSpec extends BaseSpec:

  "EnterPhoneNumberForm" should {

    "bind a valid UK mobile number" in {
      val boundForm = EnterPhoneNumberForm.form.bind(Map("enter-phone-number" -> "07700900000"))

      boundForm.errors shouldBe empty
      boundForm.value shouldBe Some(EnterPhoneNumberForm("07700900000"))
    }

    "bind a valid UK mobile number containing spaces" in {
      val boundForm = EnterPhoneNumberForm.form.bind(Map("enter-phone-number" -> "07700 900 000"))

      boundForm.errors shouldBe empty
      boundForm.value shouldBe Some(EnterPhoneNumberForm("07700 900 000"))
    }

    "return an error when the value contains non numeric characters" in {
      val boundForm = EnterPhoneNumberForm.form.bind(Map("enter-phone-number" -> "07700A90000"))

      boundForm.errors.map(_.message) should contain("enterPhoneNumber.error.invalidCharacters")
      boundForm.errors should have size 1
    }

    "return only one error message when multiple rules would fail" in {
      val boundForm = EnterPhoneNumberForm.form.bind(Map("enter-phone-number" -> "ABC"))

      boundForm.errors.map(_.message) shouldBe Seq("enterPhoneNumber.error.invalidCharacters")
    }

    "return an error when the value is not a UK mobile number" in {
      val boundForm = EnterPhoneNumberForm.form.bind(Map("enter-phone-number" -> "0207 123 4567"))

      boundForm.errors.map(_.message) should contain("enterPhoneNumber.error.invalidMobile")
    }

    "return an error when the value is missing" in {
      val boundForm = EnterPhoneNumberForm.form.bind(Map("enter-phone-number" -> ""))

      boundForm.errors.map(_.message) should contain("enterPhoneNumber.error.required")
    }
  }