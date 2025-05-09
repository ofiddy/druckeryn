package druckeryn.util

object SmallCaps:
  val smallCapsLatinAlphabet = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴩꞯʀꜱᴛᴜᴠᴡxʏᴢ".toIndexedSeq

  def toSmallCaps(str: String): String =
    str.map(c =>
      if "abcdefghijklmnopqrstuvwxyz".contains(c) then
        smallCapsLatinAlphabet("abcdefghijklmnopqrstuvwxyz".indexOf(c))
      else c
    )
