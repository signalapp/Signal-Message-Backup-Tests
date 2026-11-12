package tests

import Generators
import PermutationScope
import StandardFrames
import TestCase
import asList
import org.thoughtcrime.securesms.backup.v2.proto.FavoriteStickerList
import org.thoughtcrime.securesms.backup.v2.proto.Frame

/**
 * Tests case for the favorite stickers list, which is one frame that contains a list of at most [MAX_FAVORITE_STICKERS] stickers.
 */
object FavoriteStickerListTestCase : TestCase("favorite_sticker_list") {
  private const val MAX_FAVORITE_STICKERS = 500

  override fun PermutationScope.execute() {
    frames += StandardFrames.MANDATORY_FRAMES

    frames += Frame(
      favoriteStickerList = FavoriteStickerList(
        favoriteSticker = some(Generators.favoriteStickers().asList(1, 2, 10, MAX_FAVORITE_STICKERS))
      )
    )
  }
}
