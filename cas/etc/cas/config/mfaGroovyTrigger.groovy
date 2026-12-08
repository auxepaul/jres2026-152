import java.util.*

class SampleGroovyEventResolver {
    def run(final Object... args) {
        def (service, registeredService, authentication, httpRequest, logger) = args
        def ctx = org.apereo.cas.util.spring.ApplicationContextProvider.getApplicationContext()
        def esupOtpService = ctx.getBean("esupOtpService")
        def esupOtpUserInfos = esupOtpService.getUserInfos(authentication.principal.id)
        def esupOtpMethods = esupOtpUserInfos.get("user").get("methods").toMap().values()
        def oneMfaMethodIsActive = esupOtpMethods.stream().anyMatch { method -> method instanceof Map && method.get("active") }

        logger.info("MFA Groovy Trigger script - Active Esup-OTP MFA when the user [{}] has an active ESUP-OTP method: {}", authentication.principal.id, oneMfaMethodIsActive)

        return oneMfaMethodIsActive ? "mfa-esupotp" : null
    }
}
