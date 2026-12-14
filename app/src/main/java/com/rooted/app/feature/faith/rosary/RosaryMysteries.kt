package com.rooted.app.feature.faith.rosary

import java.time.DayOfWeek

object RosaryMysteries {

    val JOYFUL = MysterySet(
        type = MysteryType.JOYFUL,
        mysteries = listOf(
            RosaryMystery(
                number = 1,
                title = "The Annunciation",
                scriptureRef = "Luke 1:26-38",
                fruit = "Humility",
                meditation = "The Angel Gabriel announces to Mary that she is to be the Mother of God, and Mary responds with total surrender to the will of God."
            ),
            RosaryMystery(
                number = 2,
                title = "The Visitation",
                scriptureRef = "Luke 1:39-56",
                fruit = "Love of Neighbor",
                meditation = "Mary visits her cousin Elizabeth in the hill country of Judea. At Mary's greeting, the infant John the Baptist leaps in Elizabeth's womb."
            ),
            RosaryMystery(
                number = 3,
                title = "The Nativity",
                scriptureRef = "Luke 2:1-20",
                fruit = "Poverty of Spirit / Detachment",
                meditation = "Jesus Christ, the Savior of the world, is born in poverty in a humble stable in Bethlehem."
            ),
            RosaryMystery(
                number = 4,
                title = "The Presentation",
                scriptureRef = "Luke 2:22-38",
                fruit = "Obedience / Purity of Heart",
                meditation = "Mary and Joseph present the infant Jesus in the Temple according to the Law of Moses, where Simeon and Anna recognize Him as the Messiah."
            ),
            RosaryMystery(
                number = 5,
                title = "The Finding of Jesus in the Temple",
                scriptureRef = "Luke 2:41-52",
                fruit = "Joy in Finding Jesus",
                meditation = "After searching for three days, Mary and Joseph find the twelve-year-old Jesus in the Temple, sitting among the teachers."
            )
        )
    )

    val SORROWFUL = MysterySet(
        type = MysteryType.SORROWFUL,
        mysteries = listOf(
            RosaryMystery(
                number = 1,
                title = "The Agony in the Garden",
                scriptureRef = "Matthew 26:36-46",
                fruit = "Sorrow for Sin / Conformity to God's Will",
                meditation = "Jesus prays in distress in the Garden of Gethsemane, accepting the Father's will as He prepares for His passion."
            ),
            RosaryMystery(
                number = 2,
                title = "The Scourging at the Pillar",
                scriptureRef = "Matthew 27:26",
                fruit = "Purity / Mortification",
                meditation = "Jesus is bound to a pillar and brutally scourged by Roman soldiers for our sins."
            ),
            RosaryMystery(
                number = 3,
                title = "The Crowning with Thorns",
                scriptureRef = "Matthew 27:27-31",
                fruit = "Moral Courage",
                meditation = "Soldiers weave a crown of thorns and place it upon Jesus' head, mocking Him as King of the Jews."
            ),
            RosaryMystery(
                number = 4,
                title = "The Carrying of the Cross",
                scriptureRef = "John 19:16-17",
                fruit = "Patience in Suffering",
                meditation = "Jesus carries His heavy cross through the streets of Jerusalem to the hill of Calvary."
            ),
            RosaryMystery(
                number = 5,
                title = "The Crucifixion and Death of Jesus",
                scriptureRef = "Luke 23:33-46",
                fruit = "Salvation / Forgiveness",
                meditation = "Jesus is nailed to the cross and dies after three hours of agony for the redemption of all humanity."
            )
        )
    )

    val GLORIOUS = MysterySet(
        type = MysteryType.GLORIOUS,
        mysteries = listOf(
            RosaryMystery(
                number = 1,
                title = "The Resurrection",
                scriptureRef = "Matthew 28:1-10",
                fruit = "Faith",
                meditation = "Jesus rises gloriously from the dead on the third day, defeating sin and death forever."
            ),
            RosaryMystery(
                number = 2,
                title = "The Ascension",
                scriptureRef = "Luke 24:50-53",
                fruit = "Hope / Desire for Heaven",
                meditation = "Jesus ascends into heaven forty days after His resurrection, returning to the Father in glory."
            ),
            RosaryMystery(
                number = 3,
                title = "The Descent of the Holy Spirit",
                scriptureRef = "Acts 2:1-4",
                fruit = "Love of God / Holy Zeal",
                meditation = "The Holy Spirit descends upon Mary and the Apostles gathered in the Upper Room at Pentecost."
            ),
            RosaryMystery(
                number = 4,
                title = "The Assumption of Mary",
                scriptureRef = "Revelation 12:1",
                fruit = "Devotion to Mary / Grace of a Happy Death",
                meditation = "At the end of her earthly life, the Blessed Virgin Mary is assumed body and soul into heavenly glory."
            ),
            RosaryMystery(
                number = 5,
                title = "The Coronation of Mary",
                scriptureRef = "Revelation 12:1",
                fruit = "Perseverance / Trust in Mary's Intercession",
                meditation = "Mary is crowned Queen of Heaven and Earth by her Divine Son, to reign forever in glory."
            )
        )
    )

    val LUMINOUS = MysterySet(
        type = MysteryType.LUMINOUS,
        mysteries = listOf(
            RosaryMystery(
                number = 1,
                title = "The Baptism of Jesus in the Jordan",
                scriptureRef = "Matthew 3:13-17",
                fruit = "Openness to the Holy Spirit",
                meditation = "Jesus is baptized by John in the Jordan River as the Holy Spirit descends like a dove and the Father declares Him His beloved Son."
            ),
            RosaryMystery(
                number = 2,
                title = "The Wedding at Cana",
                scriptureRef = "John 2:1-11",
                fruit = "To Jesus through Mary / Fidelity",
                meditation = "At Mary's request, Jesus performs His first miracle, changing water into wine at the wedding feast in Cana."
            ),
            RosaryMystery(
                number = 3,
                title = "The Proclamation of the Kingdom",
                scriptureRef = "Mark 1:14-15",
                fruit = "Repentance and Trust in God",
                meditation = "Jesus proclaims the coming of the Kingdom of God and calls all people to conversion and belief in the Gospel."
            ),
            RosaryMystery(
                number = 4,
                title = "The Transfiguration",
                scriptureRef = "Matthew 17:1-8",
                fruit = "Desire for Holiness",
                meditation = "Jesus is transfigured in glory on Mount Tabor before Peter, James, and John, revealing His divine majesty."
            ),
            RosaryMystery(
                number = 5,
                title = "The Institution of the Eucharist",
                scriptureRef = "Matthew 26:26-30",
                fruit = "Adoration / Gratitude for the Mass",
                meditation = "At the Last Supper, Jesus institutes the Holy Eucharist, giving us His Body and Blood as spiritual food."
            )
        )
    )

    val ALL_SETS = listOf(JOYFUL, SORROWFUL, GLORIOUS, LUMINOUS)

    fun forType(type: MysteryType): MysterySet = when (type) {
        MysteryType.JOYFUL -> JOYFUL
        MysteryType.SORROWFUL -> SORROWFUL
        MysteryType.GLORIOUS -> GLORIOUS
        MysteryType.LUMINOUS -> LUMINOUS
    }

    fun suggestedMysteryType(dayOfWeek: DayOfWeek): MysteryType = when (dayOfWeek) {
        DayOfWeek.MONDAY, DayOfWeek.SATURDAY -> MysteryType.JOYFUL
        DayOfWeek.TUESDAY, DayOfWeek.FRIDAY -> MysteryType.SORROWFUL
        DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY -> MysteryType.GLORIOUS
        DayOfWeek.THURSDAY -> MysteryType.LUMINOUS
    }

    fun suggestedMysterySet(dayOfWeek: DayOfWeek): MysterySet =
        forType(suggestedMysteryType(dayOfWeek))
}
