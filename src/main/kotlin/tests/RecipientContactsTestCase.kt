package tests

import Generators
import PermutationScope
import TestCase
import nullable
import okio.ByteString.Companion.toByteString
import oneOf
import org.thoughtcrime.securesms.backup.v2.proto.AvatarColor
import org.thoughtcrime.securesms.backup.v2.proto.Contact
import org.thoughtcrime.securesms.backup.v2.proto.Frame
import org.thoughtcrime.securesms.backup.v2.proto.Recipient
import plus
import toByteArray

/**
 * Every reasonable permutation of Recipient.Contact
 */
object RecipientContactsTestCase : TestCase("recipient_contacts") {

  override fun PermutationScope.execute() {
    frames += StandardFrames.MANDATORY_FRAMES

    val (registered, notRegistered) = oneOf(
      Generators.list(Contact.Registered()),
      Generators.permutation {
        frames += Contact.NotRegistered(
          unregisteredTimestamp = someTimestamp()
        )
      }
    )

    // A shared name should only be present when the contact has no other name (profile name,
    // system name, username, or nickname), so the shared name is a oneOf against those.
    val (namesGenerator, sharedNameGenerator) = oneOf(
      Generators.permutation<Any?> {
        frames += Contact(
          username = someNullableUsername(),
          profileGivenName = some(Generators.firstNames().nullable()),
          profileFamilyName = some(Generators.lastNames().nullable()),
          nickname = Generators.permutation<Contact.Name> {
            frames += Contact.Name(
              given = some(Generators.firstNames()),
              family = some(Generators.lastNames().plus(""))
            )
          }.nullable().let { some(it) },
          systemGivenName = some(Generators.firstNames(count = 4).plus("")),
          systemFamilyName = some(Generators.lastNames(count = 3).plus("")),
          systemNickname = some(Generators.firstNames(count = 5).plus(""))
        )
      },
      Generators.permutation<Any?> {
        // A shared name with both names empty is invalid, so ensure that at least one
        // of the fields has a non-empty string.
        val givenGenerator = Generators.list("", SeededRandom.lipsum.firstName, SeededRandom.lipsum.firstName)
        val familyGenerator = Generators.list(SeededRandom.lipsum.lastName, "", SeededRandom.lipsum.lastName)

        frames += Contact.Name(
          given = some(givenGenerator),
          family = some(familyGenerator)
        )
      }
    )
    val names: Contact? = someOneOf(namesGenerator)
    val sharedName: Contact.Name? = someOneOf(sharedNameGenerator)

    val identityKey: ByteArray? = some(Generators.identityKeys().nullable())
    // A contact can't be both blocked and have profile sharing enabled.
    val (isBlocked, profileSharing) = some(
      Generators.list(
        Pair(false, false),
        Pair(false, true),
        Pair(true, false)
      )
    )
    val blockedAt = someTimestamp()
    val visibility = someEnum(Contact.Visibility::class.java)
    val hiddenAt = someTimestamp()

    frames += Frame(
      recipient = Recipient(
        id = 4,
        contact = Contact(
          aci = someUuid().toByteArray().toByteString(),
          pni = someUuid().toByteArray().toByteString(),
          username = names?.username,
          e164 = someE164(),
          blocked = isBlocked,
          visibility = visibility,
          registered = someOneOf(registered),
          notRegistered = someOneOf(notRegistered),
          profileKey = someNullableBytes(32)?.toByteString(),
          profileSharing = profileSharing,
          profileGivenName = names?.profileGivenName,
          profileFamilyName = names?.profileFamilyName,
          hideStory = someBoolean(),
          identityKey = identityKey?.toByteString(),
          identityState = someEnum(Contact.IdentityState::class.java).takeIf { identityKey != null } ?: Contact.IdentityState.DEFAULT,
          nickname = names?.nickname,
          note = some(Generators.textBody().plus("")),
          systemGivenName = names?.systemGivenName ?: "",
          systemFamilyName = names?.systemFamilyName ?: "",
          systemNickname = names?.systemNickname ?: "",
          avatarColor = someEnum(AvatarColor::class.java),
          keyTransparencyData = someNullableBytes(64)?.toByteString(),
          blockedAtTimestamp = if (isBlocked) blockedAt else 0,
          sharedName = sharedName,
          hiddenAtTimestamp = if (visibility != Contact.Visibility.VISIBLE) hiddenAt else 0
        )
      )
    )
  }
}
