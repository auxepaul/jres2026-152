boolean run(final Object... args) {
    def (authentication, principal, registeredService, provider, logger, httpRequest) = args

    def serviceUrl = httpRequest?.getParameter("service") ?: registeredService?.serviceId
    logger.info("MFA Groovy Bypass script - ServiceUrl is {}", serviceUrl)

    if (serviceUrl != null && serviceUrl.startsWith("https://esup-otp-manager.formation.lab/") && provider?.id == "mfa-esupotp") {
        def ctx = org.apereo.cas.util.spring.ApplicationContextProvider.getApplicationContext()
        def esupOtpService = ctx.getBean("esupOtpService")
        def esupOtpUserInfos = esupOtpService.getUserInfos(principal.id)
        def esupOtpMethods = esupOtpUserInfos.get("user").get("methods").toMap().values()
        def oneMfaMethodIsActive = esupOtpMethods.stream().anyMatch { method -> method instanceof Map && method.get("active") }
        
        logger.info("MFA Groovy Bypass script - Bypass Esup-OTP MFA for the esup-otp-manager app when the user [{}] has not an active ESUP-OTP method : {}", principal.id, !oneMfaMethodIsActive)
        return oneMfaMethodIsActive
    }

    return true
}
