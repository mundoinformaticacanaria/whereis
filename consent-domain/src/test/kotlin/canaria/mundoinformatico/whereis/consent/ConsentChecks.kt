package canaria.mundoinformatico.whereis.consent

private class MutableLogicalTime(var value: Long) : LogicalTime {
    override fun now(): Long = value
}

private class MutableIdentity(var verified: Boolean = true) : IdentityPrecondition {
    override fun isVerified(pair: OpaqueReference, direction: ConsentDirection): Boolean = verified
}

private var checkCount = 0

private fun expect(condition: Boolean, label: String) {
    checkCount += 1
    check(condition) { "Consent check failed: $label" }
}

private fun started(result: RequestResult): PendingHandle =
    (result as RequestResult.Started).handle

fun main() {
    val time = MutableLogicalTime(10)
    val identity = MutableIdentity()
    val gate = ConsentDomain(time, identity)
    val pair = OpaqueReference.wrap(Any())
    val otherPair = OpaqueReference.wrap(Any())
    val grantor = OpaqueReference.wrap(Any())
    val grantee = OpaqueReference.wrap(Any())
    val direction = ConsentDirection(grantor, grantee)
    val reverse = ConsentDirection(grantee, grantor)

    expect(gate.request(pair, direction, 10) == RequestResult.Expired, "request at boundary fails closed")
    val pending = started(gate.request(pair, direction, 11))
    expect(gate.request(otherPair, reverse, 12) == RequestResult.PendingExists, "only one pending request")
    expect(gate.respond(PendingHandle(), approved = true) == ResponseResult.Discarded, "foreign handle discarded")
    expect(gate.respond(pending, approved = true) == ResponseResult.Granted, "foreign response preserves pending")
    expect(!gate.consumeAuthorization(pair, reverse), "grant is directional")
    time.value = 11
    expect(!gate.consumeAuthorization(pair, direction), "grant expires at exact boundary")

    val fresh = ConsentDomain(time, identity)
    time.value = 10
    val freshHandle = started(fresh.request(pair, direction, 20))
    expect(fresh.respond(freshHandle, approved = true) == ResponseResult.Granted, "fresh grant accepted")
    expect(!fresh.consumeAuthorization(pair, reverse), "reverse direction does not inherit grant")
    expect(fresh.consumeAuthorization(pair, direction), "matching direction consumes grant")
    expect(!fresh.consumeAuthorization(pair, direction), "authorization cannot be reused")

    val declinedGate = ConsentDomain(time, identity)
    val declinedHandle = started(declinedGate.request(pair, direction, 30))
    expect(declinedGate.respond(declinedHandle, approved = false) == ResponseResult.Declined, "decline is recorded without a grant")
    expect(!declinedGate.consumeAuthorization(pair, direction), "declined request cannot authorize")

    val boundaryGate = ConsentDomain(time, identity)
    val boundaryHandle = started(boundaryGate.request(pair, direction, 11))
    time.value = 11
    expect(boundaryGate.respond(boundaryHandle, approved = true) == ResponseResult.Expired, "response at exact expiry denied")
    expect(!boundaryGate.consumeAuthorization(pair, direction), "expired response creates no grant")

    time.value = 12
    expect(ConsentDomain(time, identity).request(pair, direction, 11) == RequestResult.Expired, "request after expiry denied")

    time.value = 20
    val lateGate = ConsentDomain(time, identity)
    val lateHandle = started(lateGate.request(pair, direction, 21))
    time.value = 21
    val replacement = started(lateGate.request(otherPair, reverse, 30))
    expect(lateGate.respond(lateHandle, approved = true) == ResponseResult.Discarded, "late response cannot replace newer pending")
    expect(lateGate.respond(replacement, approved = true) == ResponseResult.Granted, "new pending remains valid")

    time.value = 30
    val revokeGate = ConsentDomain(time, identity)
    val revokeHandle = started(revokeGate.request(pair, direction, 40))
    expect(revokeGate.revoke(pair, direction), "revocation clears matching pending")
    expect(revokeGate.respond(revokeHandle, approved = true) == ResponseResult.Discarded, "revoked pending cannot grant")
    expect(!revokeGate.consumeAuthorization(pair, direction), "revoked state denies authorization")

    val grantRevocationGate = ConsentDomain(time, identity)
    val grantRevocationHandle = started(grantRevocationGate.request(pair, direction, 40))
    expect(grantRevocationGate.respond(grantRevocationHandle, approved = true) == ResponseResult.Granted, "grant exists before revocation")
    expect(grantRevocationGate.revoke(pair, direction), "revocation clears active grant")
    expect(!grantRevocationGate.consumeAuthorization(pair, direction), "revoked grant cannot be consumed")

    val changingIdentity = MutableIdentity()
    val identityGate = ConsentDomain(time, changingIdentity)
    val identityHandle = started(identityGate.request(pair, direction, 40))
    changingIdentity.verified = false
    expect(identityGate.respond(identityHandle, approved = true) == ResponseResult.IdentityUnverified, "identity rechecked at response")
    expect(!identityGate.consumeAuthorization(pair, direction), "unverified response has no grant")
    expect(ConsentDomain(time, MutableIdentity(false)).request(pair, direction, 40) == RequestResult.IdentityUnverified, "unverified request denied")

    changingIdentity.verified = true
    val consumedGate = ConsentDomain(time, changingIdentity)
    val consumedHandle = started(consumedGate.request(pair, direction, 50))
    expect(consumedGate.respond(consumedHandle, approved = true) == ResponseResult.Granted, "grant before expiry")
    changingIdentity.verified = false
    expect(!consumedGate.consumeAuthorization(pair, direction), "identity loss fails closed at consumption")
    changingIdentity.verified = true

    val afterExpiryGate = ConsentDomain(time, changingIdentity)
    val afterExpiryHandle = started(afterExpiryGate.request(pair, direction, 40))
    expect(afterExpiryGate.respond(afterExpiryHandle, approved = true) == ResponseResult.Granted, "grant starts before expiry")
    time.value = 41
    expect(!afterExpiryGate.consumeAuthorization(pair, direction), "grant after expiry is denied")

    val isolatedInstance = ConsentDomain(time, changingIdentity)
    expect(isolatedInstance.respond(consumedHandle, approved = true) == ResponseResult.Discarded, "new instance has no pending request")
    expect(!isolatedInstance.consumeAuthorization(pair, direction), "new instance has no grant")

    println("CONSENT_CHECKS=$checkCount")
}
