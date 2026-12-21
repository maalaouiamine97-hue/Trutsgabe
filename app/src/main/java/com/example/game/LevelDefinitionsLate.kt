package com.example.game

object LevelDefinitionsLate {

  fun level6FloorIsOptional(): LevelDefinition =
    LevelDefinition(
      index = 5,
      name = "Floor Is Optional",
      paletteIndex = 5,
      spawnX = 52f,
      spawnY = 410f,
      startTaunt = "Stop loitering! Those tiles expire faster than milk.",
      clearTaunt = "Your ankles must be vibrating from all that hopping.",
      platforms =
        listOf(
          PlatformDef("l6_start", 0f, 440f, 190f, 120f),
          PlatformDef("l6_pit_base", 190f, 540f, 610f, 20f),
          PlatformDef("l6_c1", 230f, 420f, 58f, 24f, PlatformKind.CRUMBLE, crumbleDelay = 0.22f),
          PlatformDef("l6_c2", 340f, 390f, 58f, 24f, PlatformKind.CRUMBLE, crumbleDelay = 0.22f),
          PlatformDef("l6_c3", 450f, 360f, 58f, 24f, PlatformKind.CRUMBLE, crumbleDelay = 0.22f),
          PlatformDef("l6_c4", 560f, 390f, 58f, 24f, PlatformKind.CRUMBLE, crumbleDelay = 0.22f),
          PlatformDef("l6_c5", 670f, 420f, 58f, 24f, PlatformKind.CRUMBLE, crumbleDelay = 0.22f),
          PlatformDef("l6_end", 785f, 440f, 215f, 120f),
          // High bait pillar
          PlatformDef("l6_pillar", 460f, 120f, 38f, 100f),
          PlatformDef("l6_left", 0f, 0f, 20f, 440f),
          PlatformDef("l6_right", 980f, 0f, 20f, 440f),
          PlatformDef("l6_ceil", 0f, 0f, 1000f, 36f),
        ),
      spikes =
        (0..14).map { i ->
          SpikeDef("l6_pit_$i", 196f + i * 39f, 514f, w = 38f, h = 26f, hidden = false)
        } +
          listOf(
            SpikeDef(
              id = "l6_sp_high",
              x = 460f,
              y = 220f,
              w = 38f,
              h = 26f,
              dir = SpikeDir.DOWN,
              hidden = true,
              triggerZone = Rect2D(425f, 230f, 105f, 150f),
              taunt = "Too greedy on that jump height!",
            ),
            SpikeDef(
              id = "l6_sp_end",
              x = 800f,
              y = 414f,
              w = 36f,
              h = 26f,
              hidden = true,
              triggerZone = Rect2D(710f, 300f, 100f, 140f),
              taunt = "Welcome back to solid ground. Ow.",
            ),
          ),
      doors =
        listOf(
          DoorDef(id = "l6_door", x = 900f, y = 384f),
        ),
    )

  fun level7DownIsUp(): LevelDefinition =
    LevelDefinition(
      index = 6,
      name = "Down Is Up",
      paletteIndex = 6,
      spawnX = 56f,
      spawnY = 410f,
      startTaunt = "Ever wanted to walk on the ceiling? No? Too bad.",
      clearTaunt = "Look at you, defying basic physics like a nerd.",
      platforms =
        listOf(
          PlatformDef("l7_f1", 0f, 440f, 280f, 120f),
          PlatformDef("l7_f_end", 650f, 440f, 350f, 120f),
          // Ceiling track with an inverted pit gap!
          PlatformDef("l7_c1", 0f, 0f, 420f, 100f),
          PlatformDef("l7_c2", 525f, 0f, 475f, 100f),
          // Safety middle pit floor visual spikes
          PlatformDef("l7_left", 0f, 0f, 20f, 560f),
          PlatformDef("l7_right", 980f, 0f, 20f, 560f),
        ),
      gravityGates =
        listOf(
          GravityGateDef(
            id = "l7_g1",
            x = 225f,
            y = 300f,
            w = 28f,
            h = 140f,
            targetGravity = -1,
            taunt = "WHEEE! Hope you emptied your pockets!",
          ),
          GravityGateDef(
            id = "l7_g2",
            x = 710f,
            y = 100f,
            w = 28f,
            h = 140f,
            targetGravity = 1,
            taunt = "Returning to Earth. Brace for impact!",
          ),
        ),
      spikes =
        listOf(
          SpikeDef(
            id = "l7_sp_ceil",
            x = 585f,
            y = 100f,
            w = 40f,
            h = 26f,
            dir = SpikeDir.DOWN,
            hidden = true,
            triggerZone = Rect2D(515f, 100f, 70f, 140f),
            taunt = "Upside-down acupuncture hits different.",
          ),
          SpikeDef(
            id = "l7_sp_end",
            x = 805f,
            y = 414f,
            w = 36f,
            h = 26f,
            hidden = false,
          ),
        ),
      doors =
        listOf(
          DoorDef(id = "l7_door", x = 895f, y = 384f),
        ),
    )

  fun level8DoubleBluff(): LevelDefinition =
    LevelDefinition(
      index = 7,
      name = "Double Bluff",
      paletteIndex = 7,
      spawnX = 54f,
      spawnY = 410f,
      startTaunt = "Two bluffs, one ceiling slammer, and a door with trust issues.",
      clearTaunt = "Okay... stop memorizing my tricks. That's cheating.",
      platforms =
        listOf(
          PlatformDef("l8_start", 0f, 440f, 185f, 120f),
          PlatformDef(
            id = "l8_drop",
            x = 185f,
            y = 440f,
            w = 95f,
            h = 120f,
            kind = PlatformKind.DROP_TRAP,
            triggerZone = Rect2D(135f, 340f, 95f, 100f),
            dropSpeed = 720f,
            taunt = "Classic trap door. Never gets old.",
          ),
          PlatformDef("l8_mid", 280f, 440f, 150f, 120f),
          PlatformDef(
            id = "l8_slam",
            x = 308f,
            y = 70f,
            w = 90f,
            h = 100f,
            kind = PlatformKind.CEILING_SLAM,
            triggerZone = Rect2D(275f, 170f, 130f, 270f),
            targetY = 340f,
            moveSpeed = 960f,
            slamRetractDelay = 0.5f,
            killsOnCrush = true,
            taunt = "Heads up! Literally too late.",
          ),
          PlatformDef(
            id = "l8_slide",
            x = 475f,
            y = 420f,
            w = 92f,
            h = 26f,
            kind = PlatformKind.SLIDE_TRAP,
            triggerZone = Rect2D(405f, 290f, 90f, 150f),
            targetX = 540f,
            targetY = 420f,
            moveSpeed = 520f,
          ),
          PlatformDef("l8_end", 670f, 440f, 330f, 120f),
          PlatformDef("l8_ledge", 860f, 360f, 110f, 22f),
          PlatformDef("l8_ceil", 0f, 0f, 1000f, 70f),
          PlatformDef("l8_left", 0f, 0f, 20f, 440f),
          PlatformDef("l8_right", 980f, 0f, 20f, 440f),
        ),
      spikes =
        listOf(
          SpikeDef(
            id = "l8_sp1",
            x = 740f,
            y = 414f,
            w = 38f,
            h = 26f,
            hidden = true,
            triggerZone = Rect2D(670f, 310f, 80f, 130f),
            taunt = "It left you a spiky parting gift!",
          ),
        ),
      doors =
        listOf(
          DoorDef(
            id = "l8_door",
            x = 720f,
            y = 384f,
            scootTrigger = Rect2D(665f, 310f, 75f, 130f),
            scootTargetX = 885f,
            scootTargetY = 384f,
            scootTaunt = "Nope! Over here now!",
            secondScootTrigger = Rect2D(800f, 310f, 95f, 130f),
            secondScootTargetX = 895f,
            secondScootTargetY = 304f,
          ),
        ),
    )

  fun level9ZeroGravityIq(): LevelDefinition =
    LevelDefinition(
      index = 8,
      name = "Zero Gravity IQ",
      paletteIndex = 8,
      spawnX = 52f,
      spawnY = 410f,
      startTaunt = "Up, down, up, down... hope you didn't eat lunch.",
      clearTaunt = "Not bad! Only one room left. Prepare to suffer.",
      platforms =
        listOf(
          PlatformDef("l9_f1", 0f, 440f, 185f, 120f),
          PlatformDef("l9_c1", 0f, 0f, 430f, 90f),
          PlatformDef(
            id = "l9_crumb",
            x = 320f,
            y = 440f,
            w = 110f,
            h = 26f,
            kind = PlatformKind.CRUMBLE,
            crumbleDelay = 0.28f,
            taunt = "Land fast, flip faster!",
          ),
          PlatformDef("l9_f2", 460f, 440f, 120f, 120f),
          PlatformDef("l9_c2", 470f, 0f, 530f, 90f),
          PlatformDef("l9_f_end", 745f, 440f, 255f, 120f),
          PlatformDef("l9_left", 0f, 0f, 20f, 560f),
          PlatformDef("l9_right", 980f, 0f, 20f, 560f),
        ),
      gravityGates =
        listOf(
          GravityGateDef("l9_g1", 140f, 300f, 26f, 140f, -1, "Ceiling check!"),
          GravityGateDef("l9_g2", 355f, 90f, 26f, 150f, 1, "Don't linger on that cracker!"),
          GravityGateDef("l9_g3", 505f, 300f, 26f, 140f, -1, "Back to the rafters!"),
          GravityGateDef("l9_g4", 785f, 90f, 26f, 140f, 1, "Touchdown! Almost there."),
        ),
      spikes =
        listOf(
          SpikeDef(
            id = "l9_sp1",
            x = 255f,
            y = 90f,
            w = 38f,
            h = 26f,
            dir = SpikeDir.DOWN,
            hidden = true,
            triggerZone = Rect2D(195f, 90f, 70f, 130f),
            taunt = "Ceiling surprise!",
          ),
          SpikeDef(
            id = "l9_sp2",
            x = 650f,
            y = 90f,
            w = 40f,
            h = 26f,
            dir = SpikeDir.DOWN,
            hidden = false,
          ),
          SpikeDef(
            id = "l9_sp_flag",
            x = 590f,
            y = 90f,
            w = 34f,
            h = 26f,
            dir = SpikeDir.DOWN,
            hidden = true,
            taunt = "Still falling for checkpoints on Level 9?",
          ),
          SpikeDef(
            id = "l9_sp_end",
            x = 845f,
            y = 414f,
            w = 34f,
            h = 26f,
            hidden = true,
            triggerZone = Rect2D(760f, 300f, 90f, 140f),
            taunt = "Last-second floor jab!",
          ),
        ),
      baitFlags =
        listOf(
          BaitFlagDef(
            id = "l9_flag",
            x = 610f,
            y = 135f,
            taunt = "Even upside-down checkpoints are lies!",
            popsSpikeIds = listOf("l9_sp_flag"),
            bounceVx = -240f,
            bounceVy = -260f,
          ),
        ),
      doors =
        listOf(
          DoorDef(id = "l9_door", x = 910f, y = 384f),
        ),
    )

  fun level10GabesFinalExam(): LevelDefinition =
    LevelDefinition(
      index = 9,
      name = "Final Exam",
      paletteIndex = 9,
      spawnX = 48f,
      spawnY = 410f,
      startTaunt = "Welcome to the finale. No mercy, no refunds, all traps enabled.",
      clearTaunt = "Wait... you actually beat ALL 10 rooms?! Impossible. I'm calling IT.",
      platforms =
        listOf(
          PlatformDef("l10_start", 0f, 440f, 145f, 120f),
          PlatformDef("l10_c1", 168f, 440f, 56f, 26f, PlatformKind.CRUMBLE, crumbleDelay = 0.22f),
          PlatformDef(
            id = "l10_drop",
            x = 245f,
            y = 440f,
            w = 80f,
            h = 120f,
            kind = PlatformKind.DROP_TRAP,
            triggerZone = Rect2D(205f, 320f, 80f, 120f),
            dropSpeed = 760f,
          ),
          PlatformDef("l10_mid", 325f, 440f, 95f, 120f),
          PlatformDef(
            id = "l10_slam",
            x = 335f,
            y = 70f,
            w = 78f,
            h = 100f,
            kind = PlatformKind.CEILING_SLAM,
            triggerZone = Rect2D(310f, 170f, 105f, 270f),
            targetY = 340f,
            moveSpeed = 1080f,
            slamRetractDelay = 0.45f,
            killsOnCrush = true,
            taunt = "Final exam says: duck faster!",
          ),
          PlatformDef(
            id = "l10_slide",
            x = 460f,
            y = 420f,
            w = 70f,
            h = 26f,
            kind = PlatformKind.SLIDE_TRAP,
            triggerZone = Rect2D(400f, 290f, 75f, 150f),
            targetX = 435f,
            targetY = 420f,
            moveSpeed = 520f,
          ),
          PlatformDef("l10_c2", 520f, 0f, 220f, 90f),
          PlatformDef("l10_ceil_left", 0f, 0f, 520f, 70f),
          PlatformDef("l10_ceil_right", 740f, 0f, 260f, 70f),
          PlatformDef("l10_land", 650f, 440f, 350f, 120f),
          // Final pedestal for real portal after fake door boing!
          PlatformDef("l10_pedestal", 855f, 315f, 115f, 22f),
          PlatformDef("l10_left", 0f, 0f, 20f, 560f),
          PlatformDef("l10_right", 980f, 0f, 20f, 560f),
        ),
      gravityGates =
        listOf(
          GravityGateDef("l10_g1", 525f, 290f, 26f, 140f, -1, "Up to the ceiling!"),
          GravityGateDef("l10_g2", 690f, 90f, 26f, 140f, 1, "Final drop!"),
        ),
      bouncePads =
        listOf(
          BouncePadDef("l10_pad", 755f, 426f, w = 44f, h = 14f, launchVy = 780f),
        ),
      spikes =
        listOf(
          SpikeDef(
            id = "l10_sp_ceil",
            x = 602f,
            y = 90f,
            w = 38f,
            h = 26f,
            dir = SpikeDir.DOWN,
            hidden = true,
            triggerZone = Rect2D(540f, 90f, 65f, 130f),
            taunt = "Final exam inverted spike!",
          ),
          SpikeDef(
            id = "l10_sp_fake",
            x = 830f,
            y = 414f,
            w = 34f,
            h = 26f,
            hidden = true,
            taunt = "One last jab for old times' sake!",
          ),
        ),
      doors =
        listOf(
          DoorDef(
            id = "l10_fake",
            x = 908f,
            y = 384f,
            isFake = true,
            fakeBounceVx = -320f,
            fakeBounceVy = -360f,
            fakeTaunt = "DID YOU REALLY THINK I'D END FAIRLY?! Real portal unlocked above!",
            popsSpikeIdsOnFake = listOf("l10_sp_fake"),
          ),
          DoorDef(
            id = "l10_real",
            x = 895f,
            y = 259f,
            initiallyHidden = true,
            revealOnDoorId = "l10_fake",
          ),
        ),
    )
}
