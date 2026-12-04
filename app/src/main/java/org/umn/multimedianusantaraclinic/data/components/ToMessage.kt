package org.umn.multimedianusantaraclinic.data.components

//import io.github.jan.supabase.auth.exception.AuthErrorCode
//import io.github.jan.supabase.auth.exception.AuthRestException
//import io.github.jan.supabase.auth.exception.AuthWeakPasswordException
//import io.github.jan.supabase.exceptions.HttpRequestException
//import java.io.IOException
//
///**
// * Three kinds of failure:
// * 1. No connection  -> the user can retry
// * 2. Server refused -> explain what is wrong (wrong password, user exists, weak password, ...)
// * 3. Unexpected 	-> generic message (the cause is logged by the ViewModel)
// */
//fun Exception.toMessage(): String = when (this) {
//    is HttpRequestException, is IOException ->
//        "No connection. Try again."
//
//    is AuthWeakPasswordException ->
//        "Password is too weak. Use at least 8 characters."
//
//    is AuthRestException -> when (errorCode) {
//        AuthErrorCode.InvalidCredentials ->
//            "Email or password is incorrect."
//
//        AuthErrorCode.UserAlreadyExists, AuthErrorCode.EmailExists ->
//            "This email is already registered. Try signing in."
//
//        AuthErrorCode.WeakPassword ->
//            "Password is too weak. Use at least 6 characters."
//
//        AuthErrorCode.EmailAddressInvalid ->
//            "The email address is not valid."
//
//        AuthErrorCode.EmailNotConfirmed ->
//            "Please confirm your email first."
//
//        AuthErrorCode.OverRequestRateLimit, AuthErrorCode.OverEmailSendRateLimit ->
//            "Too many attempts. Please wait a moment and try again."
//
//        AuthErrorCode.SignupDisabled, AuthErrorCode.EmailProviderDisabled ->
//            "Email sign in is turned off in the Supabase project."
//
//        else -> "The server refused the request. Check your input."
//    }
//
//    else -> "Something went wrong."
//}
