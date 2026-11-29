package de.ccc.events.postixkiosk.print.printer

class ESCPOS {
    companion object {
        const val ESC: Byte = 0x1B
        const val FS: Byte = 0x1C
        const val GS: Byte = 0x1D
        const val RS: Byte = 0x1E
        const val BEL: Byte = 0x07
        const val SUB: Byte = 0x1A
        const val FONTA: String = "a"
        const val FONTB: String = "b"
        const val FONTC: String = "c" // only for Dialect.StarPRNT
        const val LEFT: String = "left"
        const val CENTER: String = "center"
        const val RIGHT: String = "right"

        enum class CharacterCodeTable(val codeTable: Int) {
            PC437(0),
            Katakana(1),
            PC850(2),
            Multilingual(2),
            PC860(3),
            Portuguese(3),
            PC863(4),
            CanadianFrench(4),
            PC865(5),
            Nordic(5),
            WPC1252(16),
            PC866(17),
            Cyrillic2(17),
            PC852(18),
            Latin2(18),
            PC858(19),
            Euro(19),
            Thai42(20),
            Thai11(21),
            Thai13(22),
            Thai14(23),
            Thai16(24),
            Thai17(25),
            Thai18(26),
            StarCp1252(32),
            UserDefined1(254),
            UserDefined2(255)
        }

        enum class InternationalCharacterSet(val country: Int) {
            USA(0),
            France(1),
            Germany(2),
            UK(3),
            Denmark1(4),
            Sweden(5),
            Italy(6),
            Spain1(7),
            Japan(8),
            Norway(9),
            Denmark2(10),
            Spain2(11),
            LatinAmerica(12),
            Korea(13),
            Slovenia(14),
            Croatia(14),
            China(15),
            Vietnam(16),
            Arabia(17),
            IndiaDevanagari(66),
            IndiaBengali(67),
            IndiaTamil(68),
            IndiaTelugu(69),
            IndiaAssamese(70),
            IndiaOriya(71),
            IndiaKannada(72),
            IndiaMalayalam(73),
            IndiaGujarati(74),
            IndiaPunjabi(75),
            IndiaMarathi(82)
        }

        enum class Cashdrawer(val number: Int) {
            Drawer1(0),
            Drawer2(1)
        }

        enum class Dialect(val description: String) {
            EpsonDefault("Epson, Bixolon, Metapace, SNBC"),
            Sunmi("Sunmi"),
            IMin("iMin"),
            StarPRNT("StarPRNT")
        }
    }
}