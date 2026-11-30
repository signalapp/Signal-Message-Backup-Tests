package tests

import Generators
import PermutationScope
import StandardFrames
import TestCase
import okio.ByteString.Companion.toByteString
import org.thoughtcrime.securesms.backup.v2.proto.*

/**
 * Deleted group tombstones, whose snapshot only retains the title, revision, and terminated flag.
 */
object RecipientGroupsDeletedTombstoneTestCase : TestCase("recipient_groups_deleted_tombstone") {

  override fun PermutationScope.execute() {
    frames += StandardFrames.MANDATORY_FRAMES

    val groupRecipientId = 10L

    frames += Frame(
      recipient = Recipient(
        id = groupRecipientId,
        group = Group(
          masterKey = someBytes(32).toByteString(),
          deletedTombstone = true,
          snapshot = Group.GroupSnapshot(
            title = Group.GroupAttributeBlob(
              title = some(Generators.titles())
            ),
            version = somePositiveInt(),
            terminated = someBoolean()
          ),
          avatarColor = someEnum(AvatarColor::class.java)
        )
      )
    )

    frames += Frame(
      chat = Chat(
        id = 1,
        recipientId = groupRecipientId,
        expireTimerVersion = 1
      )
    )
  }
}
