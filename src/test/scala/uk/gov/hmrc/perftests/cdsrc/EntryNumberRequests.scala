/*
 * Copyright 2023 HM Revenue & Customs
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

package uk.gov.hmrc.perftests.cdsrc

import io.gatling.core.Predef._
import io.gatling.core.action.builder.ActionBuilder
import io.gatling.core.check.CheckBuilder
import io.gatling.core.check.regex.RegexCheckType
import io.gatling.http.Predef._
import io.gatling.http.request.builder.HttpRequestBuilder
import uk.gov.hmrc.performance.conf.ServicesConfiguration

import scala.concurrent.duration.DurationInt

object EntryNumberRequests extends ServicesConfiguration with RequestUtils {

  val baseUrl: String                       = baseUrlFor("cds-reimbursement-claim-frontend")
  val baseUrlUploadCustomsDocuments: String = baseUrlFor("upload-customs-documents-frontend")
  val route: String                         = "claim-back-import-duty-vat"
  val route1: String                        = "claim-back-import-duty-vat/overpayments"

  val authUrl: String = baseUrlFor("auth-login-stub")
  val redirect        = s"$baseUrl/$route/start/claim-for-reimbursement"
  val redirect1       = s"$baseUrl/$route/start"
  val CsrfPattern     = """<input type="hidden" name="csrfToken" value="([^"]+)""""

  def saveCsrfToken(): CheckBuilder[RegexCheckType, String] = regex(_ => CsrfPattern).saveAs("csrfToken")

  def getCdsrStartPage1: HttpRequestBuilder =
    http("Get cdsr start page")
      .get(s"$baseUrl/$route/start": String)
      .check(status.is(200))
      .check(regex("Claim for reimbursement of import duties").exists)

  def getCdsrStartPage: HttpRequestBuilder =
    http("post cdsr start page")
      .get(s"$baseUrl/$route/start": String)
      .check(status.is(303))

  def getCheckEoriDetailsPage: HttpRequestBuilder =
    http("get check eori details page")
      .get(s"$baseUrl/$route/check-eori-details": String)
      .check(saveCsrfToken())
      .check(status.in(200, 303))
      .check(regex("Check if this is the correct EORI"))

  def postCheckEoriDetailsPage: HttpRequestBuilder =
    http("post check eori details page")
      .post(s"$baseUrl/$route/check-eori-details": String)
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .formParam("check-eori-details", _ => "0")
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).is(s"/$route/choose-claim-type": String))

  def getSelectNumberOfClaimsPage: HttpRequestBuilder =
    http("get the select number of claims page")
      .get(s"$baseUrl/$route/choose-claim-type": String)
      .check(status.is(200))
      .check(saveCsrfToken())
      .check(regex("choose-claim-type"))

  def postSelectNumberOfClaimsPage: HttpRequestBuilder =
    http("post the select number of claims page")
      .post(s"$baseUrl/$route/choose-claim-type": String)
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .formParam("select-number-of-claims", _ => "0")
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).is(s"/$route/single/enter-movement-reference-number": String))

  def getStartMRNPage: HttpRequestBuilder =
    http("get MRN page")
      .get(s"$baseUrl/$route/enter-movement-reference-number": String)
      .check(saveCsrfToken())
      .check(status.is(200))

  def getMRNPage: HttpRequestBuilder =
    http("get MRN page")
      .get(s"$baseUrl/$route/single/enter-movement-reference-number": String)
      .check(saveCsrfToken())
      .check(status.is(200))
      .check(regex("What is your Movement Reference Number (MRN)?"))

  def postMRNPage: HttpRequestBuilder =
    http("post MRN page")
      .post(s"$baseUrl/$route/single/enter-movement-reference-number": String)
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .formParam("enter-movement-reference-number", _ => "666541198B49856762")
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).is(s"/$route/single/enter-declaration-details": String))

  def getEnterDeclarationDetails: HttpRequestBuilder =
    http("get declaration details page")
      .get(s"$baseUrl/$route/single/enter-declaration-details": String)
      .check(saveCsrfToken())
      .check(status.is(200))
      .check(regex("Enter declaration details"))

  def postEnterDeclarationDetails: HttpRequestBuilder =
    http("post declaration details page")
      .post(s"$baseUrl/$route/single/enter-declaration-details": String)
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .formParam("enter-declaration-details.day", _ => "01")
      .formParam("enter-declaration-details.month", _ => "01")
      .formParam("enter-declaration-details.year", _ => "2020")
      .formParam("enter-declaration-details.place-of-import", _ => "london")
      .formParam("enter-declaration-details.importer-name", _ => "john")
      .formParam("enter-declaration-details.importer-email-address", _ => "test@test.com")
      .formParam("enter-declaration-details.importer-phone-number", _ => "0783635281")
      .formParam("enter-declaration-details.declarant-name", _ => "steeve")
      .formParam("enter-declaration-details.declarant-email-address", _ => "steeve@test.com")
      .formParam("enter-declaration-details.declarant-phone-number", _ => "0783635281")
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).is(s"/$route/single/who-is-the-declarant": String))

  def getWhoIsDeclarantPage: HttpRequestBuilder =
    http("get who is declarant page")
      .get(s"$baseUrl/$route/single/who-is-the-declarant": String)
      .check(saveCsrfToken())
      .check(status.is(200))
      .check(regex("Who is making this claim?"))

  def postWhoIsDeclarantPage: HttpRequestBuilder =
    http("post who is declarant page")
      .post(s"$baseUrl/$route/single/who-is-the-declarant": String)
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .formParam("select-who-is-making-the-claim", _ => "0")
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).is(s"/$route/single/enter-your-details-as-registered-with-cds": String))

  def getEnterYourDetailsAsRegisteredWithCdsPage: HttpRequestBuilder =
    http("get enter your details as registered with cds page")
      .get(s"$baseUrl/$route/single/enter-your-details-as-registered-with-cds": String)
      .check(saveCsrfToken())
      .check(status.is(200))
      .check(regex("Enter your details as registered with CDS"))

  def postEnterYourDetailsAsRegisteredWithCdsPage: HttpRequestBuilder =
    http("post enter your details as registered with cds page")
      .post(s"$baseUrl/$route/single/enter-your-details-as-registered-with-cds": String)
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .formParam("enter-claimant-details-as-registered-with-cds.individual-full-name", _ => "James")
      .formParam("enter-claimant-details-as-registered-with-cds.individual-email", _ => "james@test.com")
      .formParam("nonUkAddress-line1", _ => "Wharry court")
      .formParam("nonUkAddress-line2", _ => "")
      .formParam("nonUkAddress-line3", _ => "")
      .formParam("nonUkAddress-line4", _ => "London")
      .formParam("postcode", _ => "ne7 7ty")
      .formParam("countryCode", _ => "GB")
      .formParam("enter-claimant-details-as-registered-with-cds.add-company-details", _ => "true")
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).is(s"/$route/single/enter-your-contact-details": String))

  def getEnterYourContactDetailsPage: HttpRequestBuilder =
    http("get enter your contact details page")
      .get(s"$baseUrl/$route/single/enter-your-contact-details": String)
      .check(saveCsrfToken())
      .check(status.is(200))
      .check(regex("Enter your contact details"))

  def postEnterYourContactDetailsPage: HttpRequestBuilder =
    http("post enter your contact details page")
      .post(s"$baseUrl/$route/single/enter-your-contact-details": String)
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .formParam("enter-your-contact-details.contact-name", _ => "Infotech")
      .formParam("enter-your-contact-details.contact-email", _ => "test@test.com")
      .formParam("enter-your-contact-details.contact-phone-number", _ => "00371790133")
      .formParam("nonUkAddress-line1", _ => " 39 street")
      .formParam("nonUkAddress-line2", _ => "")
      .formParam("nonUkAddress-line3", _ => "")
      .formParam("nonUkAddress-line4", _ => "Denver")
      .formParam("postcode", _ => "cv4 4ah")
      .formParam("countryCode", _ => "IT")
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).is(s"/$route/single/enter-reason-for-claim-and-basis": String))

  def getEnterReasonForClaimAndBasisPage: HttpRequestBuilder =
    http("get enter reason for claim and basis page")
      .get(s"$baseUrl/$route/single/enter-reason-for-claim-and-basis": String)
      .check(saveCsrfToken())
      .check(status.is(200))
      .check(regex("Select the reason and or basis for claim"))

  def postEnterReasonForClaimAndBasisPage: HttpRequestBuilder =
    http("post enter reason for claim and basis page")
      .post(s"$baseUrl/$route/single/enter-reason-for-claim-and-basis": String)
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .formParam("select-reason-and-basis-for-claim.basis", _ => "2")
      .formParam("select-reason-and-basis-for-claim.reason", _ => "1")
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).is(s"/$route/single/enter-commodity-details": String))

  def getEnterCommodityDetailsPage: HttpRequestBuilder =
    http("get enter commodity details page")
      .get(s"$baseUrl/$route/single/enter-commodity-details": String)
      .check(saveCsrfToken())
      .check(status.is(200))
      .check(regex("Tell us the reason for this claim"))

  def postEnterCommodityDetailsPage: HttpRequestBuilder =
    http("post enter commodity details page")
      .post(s"$baseUrl/$route/single/enter-commodity-details": String)
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .formParam("enter-commodities-details", _ => "phones")
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).is(s"/$route/single/select-duties": String))

  def getSelectDutiesPage: HttpRequestBuilder =
    http("get select duties page")
      .get(s"$baseUrl/$route/single/select-duties": String)
      .check(saveCsrfToken())
      .check(status.is(200))
      .check(regex("Select the duties you want to claim for"))

  def postSelectDutiesPage: HttpRequestBuilder =
    http("post select duties page")
      .post(s"$baseUrl/$route/single/select-duties": String)
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .formParam("select-duties[]", _ => "A00")
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).is(s"/$route/single/start-claim": String))

  def getStartClaimPage: HttpRequestBuilder =
    http("get start claim page")
      .get(s"$baseUrl/$route/single/start-claim": String)
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).saveAs("action3"))

  def getEnterClaimPage: HttpRequestBuilder =
    http("get enter claim page")
      .get { session =>
        val Location = session.attributes("action3")
        s"$baseUrl$Location"
      }
      .check(status.is(200))
      .check(regex("Enter the claim amount for duty A00 - Customs Duty"))

  def postEnterClaimPage: HttpRequestBuilder =
    http("post enter claim page")
      .post { session =>
        val Location = session.attributes("action3")
        s"$baseUrl$Location"
      }
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .formParam("enter-claim.paid-amount", _ => "1000")
      .formParam("enter-claim.claim-amount", _ => "123")
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).is(s"/$route/single/check-claim": String))

  def getCheckClaimPage: HttpRequestBuilder =
    http("get check claim page")
      .get(s"$baseUrl/$route/single/check-claim": String)
      .check(status.is(200))
      .check(regex("Check the repayment claim totals for all MRNs"))

  def postCheckClaimPage: HttpRequestBuilder =
    http("post check claim page")
      .post(s"$baseUrl/$route/single/check-claim": String)
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .formParam("check-claim-summary", _ => "0")
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).is(s"/$route/single/enter-bank-account-details": String))

  def getEnterBankAccountDetailsPage: HttpRequestBuilder =
    http("get enter bank account details page")
      .get(s"$baseUrl/$route/single/enter-bank-account-details": String)
      .check(saveCsrfToken())
      .check(status.is(200))
      .check(regex("Enter bank account details"))

  def PostEnterBankAccountDetailsPage: HttpRequestBuilder =
    http("post enter bank account details page")
      .post(s"$baseUrl/$route/single/enter-bank-account-details": String)
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .formParam("enter-bank-details.account-name", _ => "NatWest")
      .formParam("enter-bank-details[]", _ => "true")
      .formParam("enter-bank-details.sort-code", _ => "123456")
      .formParam("enter-bank-details.account-number", _ => "12345678")
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).is(s"/$route/single/supporting-evidence/upload-supporting-evidence": String))

  def getUploadDocumentsChooseFilePage: HttpRequestBuilder =
    http("get upload documents choose file page")
      .get(s"$baseUrlUploadCustomsDocuments/upload-customs-documents/choose-files": String)
      .check(saveFileUploadUrl)
      .check(saveCallBack)
      .check(saveAmazonDate)
      .check(saveSuccessRedirect)
      .check(saveAmazonCredential)
      .check(saveUpscanInitiateResponse)
      .check(saveUpscanInitiateReceived)
      .check(saveRequestId)
      .check(saveAmazonAlgorithm)
      .check(saveKey)
      .check(saveAmazonSignature)
      .check(saveErrorRedirect)
      .check(saveSessionId)
      .check(savePolicy)
      .check(status.is(200))
      .check(regex("Add documents to support your claim"))

  def postUploadDocumentsChoosefilesPage: HttpRequestBuilder =
    http("post upload documents choose file page")
      .post("${fileUploadAmazonUrl}")
      .header("Content-Type", "multipart/form-data; boundary=----WebKitFormBoundaryjoqtomO5urVl5B6N")
      .asMultipartForm
      .bodyPart(StringBodyPart("x-amz-meta-callback-url", "${callBack}"))
      .bodyPart(StringBodyPart("x-amz-date", "${amazonDate}"))
      .bodyPart(StringBodyPart("success_action_redirect", "${successRedirect}"))
      .bodyPart(StringBodyPart("x-amz-credential", "${amazonCredential}"))
      .bodyPart(StringBodyPart("x-amz-meta-upscan-initiate-response", "${upscanInitiateResponse}"))
      .bodyPart(StringBodyPart("x-amz-meta-upscan-initiate-received", "${upscanInitiateReceived}"))
      .bodyPart(StringBodyPart("x-amz-meta-request-id", "${requestId}"))
      .bodyPart(StringBodyPart("x-amz-algorithm", "${amazonAlgorithm}"))
      .bodyPart(StringBodyPart("key", "${key}"))
      .bodyPart(StringBodyPart("x-amz-signature", "${amazonSignature}"))
      .bodyPart(StringBodyPart("error_action_redirect", "${errorRedirect}"))
      .bodyPart(StringBodyPart("x-amz-meta-original-filename", "validFile.png"))
      .bodyPart(StringBodyPart("acl", "private"))
      .bodyPart(StringBodyPart("x-amz-meta-session-id", "${sessionId}"))
      .bodyPart(StringBodyPart("x-amz-meta-consuming-service", "cds-reimbursement-claim-frontend"))
      .bodyPart(StringBodyPart("policy", "${policy}"))
      .bodyPart(RawFileBodyPart("file", "data/pixel.jpg"))
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).saveAs("UpscanResponseSuccess"))

  def getScanProgressWaitPage: HttpRequestBuilder =
    http("get scan progress wait page")
      .get("${UpscanResponseSuccess}")
      .check(status.in(303, 200))

  def postScanProgressWaitPage: HttpRequestBuilder =
    http("post scan progress wait page")
      .post(s"$baseUrl" + "${actionlll}")
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).saveAs("scanPage"))

  def postScanProgressWaitPage1: List[ActionBuilder] =
    asLongAs(session => session("selectPage").asOption[String].isEmpty)(
      pause(2.second).exec(
        http(" post scan progressing wait page1")
          .get(s"$baseUrl" + "${scanPage}")
          .check(status.in(303, 200))
          .check(header("Location".asInstanceOf[CharSequence]).optional.saveAs("selectPage"))
      )
    ).actionBuilders

  def getUploadCustomsDocumentsPage: HttpRequestBuilder =
    http("get upload customs documents page")
      .get(s"$baseUrlUploadCustomsDocuments/upload-customs-documents")
      .check(status.is(303))

  def getUploadCustomsDocumentsChooseFilePage: HttpRequestBuilder =
    http("get upload customs documents choose files page")
      .get(s"$baseUrlUploadCustomsDocuments/upload-customs-documents/choose-files": String)
      .check(status.is(200))
      .check(regex("Add documents to support your claim"))

  def getUploadedFilesPage: HttpRequestBuilder =
    http("get uploaded files page")
      .get(s"$baseUrlUploadCustomsDocuments/upload-customs-documents/choose-files": String)
      .check(status.is(200))
      .check(regex("""data-status-url\s*=\s*"([^"]+)"""").saveAs("fileVerificationUrl"))

  def getFileVerificationStatusPage: List[ActionBuilder] =
    asLongAs(session => session("fileStatus").asOption[String].forall(s => s == "WAITING" || s == "NOT_UPLOADED"))(
      pause(2.second).exec(
        http("get the file verification status page")
          .get(s"$baseUrlUploadCustomsDocuments" + "#{fileVerificationUrl}")
          .check(status.in(200, 303))
          .check(jsonPath("$.fileStatus").in("WAITING", "ACCEPTED", "NOT_UPLOADED", "REJECTED").saveAs("fileStatus"))
      )
    ).actionBuilders

  def getCheckAnswersAcceptSendPage: HttpRequestBuilder =
    http("get check answers and send page")
      .get(s"$baseUrl/$route1/single/check-answers-accept-send": String)
      .check(saveCsrfToken())
      .check(status.is(200))
      .check(regex("Check your answers before sending your claim"))

  def postCheckAnswersAcceptSendPage: HttpRequestBuilder =
    http("post check answers and send page")
      .post(s"$baseUrl/$route1/single/check-answers-accept-send": String)
      .formParam("csrfToken", session => session("csrfToken").as[String])
      .check(status.is(303))
      .check(header("Location".asInstanceOf[CharSequence]).is(s"/$route1/single/claim-submitted": String))

  def getClaimSubmittedPage: HttpRequestBuilder =
    http("get submitted page")
      .get(s"$baseUrl/$route1/single/claim-submitted": String)
      .check(status.is(200))
      .check(regex("Claim submitted"))
      .check(regex("Your claim reference number"))

}
