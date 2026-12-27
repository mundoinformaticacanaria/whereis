package canaria.mundoinformatico.whereis.consent

/** Opaque in-memory reference. The domain compares tokens but does not interpret them. */
class OpaqueReference private constructor(private val token: Any) {
    override fun equals(other: Any?): Boolean =
        other is OpaqueReference && token === other.token

    override fun hashCode(): Int = System.identityHashCode(token)

    companion object {
        fun wrap(token: Any): OpaqueReference = OpaqueReference(token)
    }
}

/** A grant from [grantor] to [grantee]; reversing the fields is a different direction. */
data class ConsentDirection(
    val grantor: OpaqueReference,
    val grantee: OpaqueReference,
)

/** Caller-provided precondition only; this interface does not implement authentication. */
fun interface IdentityPrecondition {
    fun isVerified(pair: OpaqueReference, direction: ConsentDirection): Boolean
}

/** Logical time is supplied by the caller; this domain reads no system clock. */
fun interface LogicalTime {
    fun now(): Long
}

class PendingHandle internal constructor()

sealed interface RequestResult {
    data class Started(val handle: PendingHandle) : RequestResult
    data object PendingExists : RequestResult
    data object Expired : RequestResult
    data object IdentityUnverified : RequestResult
}

sealed interface ResponseResult {
    data object Granted : ResponseResult
    data object Declined : ResponseResult
    data object Expired : ResponseResult
    data object IdentityUnverified : ResponseResult
    data object Discarded : ResponseResult
}

/** In-memory, single-pending consent gate. Authorization can be consumed only once. */
class ConsentDomain(
    private val logicalTime: LogicalTime,
    private val identity: IdentityPrecondition,
) {
    private data class Pending(
        val handle: PendingHandle,
        val pair: OpaqueReference,
        val direction: ConsentDirection,
        val expiresAt: Long,
    )

    private data class Grant(
        val pair: OpaqueReference,
        val direction: ConsentDirection,
        val expiresAt: Long,
    )

    private var pending: Pending? = null
    private var grant: Grant? = null

    fun request(
        pair: OpaqueReference,
        direction: ConsentDirection,
        expiresAt: Long,
    ): RequestResult {
        val now = logicalTime.now()
        val existing = pending
        if (existing != null && now < existing.expiresAt) return RequestResult.PendingExists
        if (existing != null) pending = null
        if (now >= expiresAt) return RequestResult.Expired
        if (!identity.isVerified(pair, direction)) return RequestResult.IdentityUnverified

        clearGrant(pair, direction)
        val handle = PendingHandle()
        pending = Pending(handle, pair, direction, expiresAt)
        return RequestResult.Started(handle)
    }

    fun respond(handle: PendingHandle, approved: Boolean): ResponseResult {
        val current = pending ?: return ResponseResult.Discarded
        if (current.handle !== handle) return ResponseResult.Discarded

        pending = null
        if (logicalTime.now() >= current.expiresAt) {
            clearGrant(current.pair, current.direction)
            return ResponseResult.Expired
        }
        if (!identity.isVerified(current.pair, current.direction)) {
            clearGrant(current.pair, current.direction)
            return ResponseResult.IdentityUnverified
        }
        if (!approved) {
            clearGrant(current.pair, current.direction)
            return ResponseResult.Declined
        }

        grant = Grant(current.pair, current.direction, current.expiresAt)
        return ResponseResult.Granted
    }

    fun revoke(pair: OpaqueReference, direction: ConsentDirection): Boolean {
        val hadGrant = grant?.matches(pair, direction) == true
        val hadPending = pending?.matches(pair, direction) == true
        if (hadGrant) grant = null
        if (hadPending) pending = null
        return hadGrant || hadPending
    }

    /** Returns and consumes a matching, unexpired grant after rechecking the precondition. */
    fun consumeAuthorization(pair: OpaqueReference, direction: ConsentDirection): Boolean {
        val current = grant ?: return false
        if (!current.matches(pair, direction)) return false
        if (logicalTime.now() >= current.expiresAt || !identity.isVerified(pair, direction)) {
            grant = null
            return false
        }
        grant = null
        return true
    }

    private fun clearGrant(pair: OpaqueReference, direction: ConsentDirection) {
        if (grant?.matches(pair, direction) == true) grant = null
    }

    private fun Pending.matches(pair: OpaqueReference, direction: ConsentDirection): Boolean =
        this.pair == pair && this.direction == direction

    private fun Grant.matches(pair: OpaqueReference, direction: ConsentDirection): Boolean =
        this.pair == pair && this.direction == direction
}
