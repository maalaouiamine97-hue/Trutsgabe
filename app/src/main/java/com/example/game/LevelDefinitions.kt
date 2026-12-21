package com.example.game

object LevelDefinitions {
  val levels: List<LevelDefinition> by lazy {
    listOf(
      level1WelcomeMat(),
      level2SafetyFirst(),
      level3TrustTheArrow(),
      level4CeilingFan(),
      level5MoveAlong(),
      LevelDefinitionsLate.level6FloorIsOptional(),
      LevelDefinitionsLate.level7DownIsUp(),
      LevelDefinitionsLate.level8DoubleBluff(),
      LevelDefinitionsLate.level9ZeroGravityIq(),
      LevelDefinitionsLate.level10GabesFinalExam(),
    )
  }

  private fun level1WelcomeMat(): LevelDefinition =
    LevelDefinition(
      index = 0,
      name = "Welcome Mat",
      paletteIndex = 0,
      spawnX = 70f,
      spawnY = 410f,
      startTaunt = "Just walk to the glowing door. Seriously, I wouldn't mess with you on Level 1.",
      clearTaunt = "Fine. That one was a warm-up. Don't get cocky.",
      platforms =
        listOf(
          PlatformDef("l1_floor_a", 0f, 440f, 380f, 120f),
          PlatformDef(
            id = "l1_drop",
            x = 380f,
            y = 440f,
            w = 120f,
            h = 120f,
            kind = PlatformKind.DROP_TRAP,
            triggerZone = Rect2D(310f, 340f, 120f, 110f),
            dropSpeed = 680f,
            taunt = "Oops. Did I forget to screw in that floor?",
          ),
          PlatformDef("l1_floor_b", 500f, 440f, 500f, 120f),
          // Framing walls
          PlatformDef("l1_left", 0f, 0f, 20f, 440f),
          PlatformDef("l1_right", 980f, 0f, 20f, 440f),
          PlatformDef("l1_ceil", 0f, 0f, 1000f, 36f),
        ),
      spikes =
        listOf(
          SpikeDef(
            id = "l1_sp_1",
            x = 768f,
            y = 414f,
            w = 36f,
            h = 26f,
            hidden = true,
            triggerZone = Rect2D(670f, 320f, 90f, 120f),
            taunt = "Hey, look! The door was shy AND armed.",
          ),
        ),
      doors =
        listOf(
          DoorDef(
            id = "l1_door",
            x = 730f,
            y = 384f,
            scootTrigger = Rect2D(640f, 320f, 90f, 120f),
            scootTargetX = 885f,
            scootTargetY = 384f,
            scootTaunt = "Psych! The door moved two feet to the right.",
          ),
        ),
      signs =
        listOf(
          SignHintDef(165f, 404f, "TOTALLY SAFE →"),
        ),
    )

  private fun level2SafetyFirst(): LevelDefinition =
    LevelDefinition(
      index = 1,
      name = "Safety First",
      paletteIndex = 1,
      spawnX = 64f,
      spawnY = 410f,
      startTaunt = "Jump the tiny gap and land right on the arrow. I promise nothing pointy is there.",
      clearTaunt = "Okay, you've got reflexes. Let's fix that.",
      platforms =
        listOf(
          PlatformDef("l2_f1", 0f, 440f, 220f, 120f),
          PlatformDef("l2_f2", 340f, 440f, 220f, 120f),
          PlatformDef(
            id = "l2_crumb1",
            x = 580f,
            y = 440f,
            w = 90f,
            h = 26f,
            kind = PlatformKind.CRUMBLE,
            crumbleDelay = 0.22f,
            taunt = "That platform is made of dry crackers.",
          ),
          PlatformDef("l2_f3", 700f, 440f, 300f, 120f),
          PlatformDef("l2_left", 0f, 0f, 20f, 440f),
          PlatformDef("l2_right", 980f, 0f, 20f, 440f),
          PlatformDef("l2_ceil", 0f, 0f, 1000f, 36f),
        ),
      spikes =
        listOf(
          SpikeDef(
            id = "l2_sp_land",
            x = 348f,
            y = 414f,
            w = 42f,
            h = 26f,
            hidden = true,
            triggerZone = Rect2D(210f, 280f, 155f, 160f),
            taunt = "Surprise landing pad! Sharp, right?",
          ),
          SpikeDef(
            id = "l2_sp_exit",
            x = 768f,
            y = 414f,
            w = 38f,
            h = 26f,
            hidden = true,
            triggerZone = Rect2D(695f, 310f, 75f, 130f),
            taunt = "Right at the finish line. Chef's kiss.",
          ),
        ),
      doors =
        listOf(
          DoorDef(id = "l2_door", x = 885f, y = 384f),
        ),
      signs =
        listOf(
          SignHintDef(368f, 404f, "↓ LAND HERE"),
        ),
    )

  private fun level3TrustTheArrow(): LevelDefinition =
    LevelDefinition(
      index = 2,
      name = "Trust the Flag",
      paletteIndex = 2,
      spawnX = 56f,
      spawnY = 410f,
      startTaunt = "Ooh, a checkpoint flag! Touch it to save your progress. (Maybe.)",
      clearTaunt = "You skipped my favorite checkpoint! Rude.",
      platforms =
        listOf(
          PlatformDef("l3_f1", 0f, 440f, 310f, 120f),
          PlatformDef("l3_c1", 345f, 440f, 52f, 26f, PlatformKind.CRUMBLE, crumbleDelay = 0.24f),
          PlatformDef("l3_c2", 422f, 440f, 52f, 26f, PlatformKind.CRUMBLE, crumbleDelay = 0.24f),
          PlatformDef("l3_c3", 499f, 440f, 52f, 26f, PlatformKind.CRUMBLE, crumbleDelay = 0.24f),
          PlatformDef("l3_mid", 585f, 440f, 130f, 120f),
          PlatformDef("l3_end", 815f, 440f, 185f, 120f),
          PlatformDef("l3_left", 0f, 0f, 20f, 440f),
          PlatformDef("l3_right", 980f, 0f, 20f, 440f),
          PlatformDef("l3_ceil", 0f, 0f, 1000f, 36f),
        ),
      spikes =
        listOf(
          SpikeDef(
            id = "l3_sp_flag",
            x = 180f,
            y = 414f,
            w = 38f,
            h = 26f,
            hidden = true,
            taunt = "HAHA! The checkpoint called in reinforcements.",
          ),
          SpikeDef(
            id = "l3_sp_mid",
            x = 632f,
            y = 414f,
            w = 36f,
            h = 26f,
            hidden = false,
          ),
          SpikeDef(
            id = "l3_sp_end",
            x = 822f,
            y = 414f,
            w = 34f,
            h = 26f,
            hidden = true,
            triggerZone = Rect2D(720f, 290f, 105f, 150f),
            taunt = "One more poke for good measure!",
          ),
        ),
      baitFlags =
        listOf(
          BaitFlagDef(
            id = "l3_flag",
            x = 248f,
            y = 440f,
            taunt = "CHECKPOINT! ...just kidding, it's a spring trap.",
            popsSpikeIds = listOf("l3_sp_flag"),
            bounceVx = -260f,
            bounceVy = -390f,
          ),
        ),
      doors =
        listOf(
          DoorDef(id = "l3_door", x = 900f, y = 384f),
        ),
    )

  private fun level4CeilingFan(): LevelDefinition =
    LevelDefinition(
      index = 3,
      name = "Ceiling Fan",
      paletteIndex = 3,
      spawnX = 62f,
      spawnY = 410f,
      startTaunt = "Nothing below you can hurt you today. Try looking up instead.",
      clearTaunt = "Wow, you outran concrete. Barely.",
      platforms =
        listOf(
          PlatformDef("l4_floor", 0f, 440f, 1000f, 120f),
          PlatformDef("l4_ceil", 0f, 0f, 1000f, 76f),
          PlatformDef("l4_left", 0f, 0f, 20f, 440f),
          PlatformDef("l4_right", 980f, 0f, 20f, 440f),
          // Slammer 1
          PlatformDef(
            id = "l4_slam1",
            x = 290f,
            y = 76f,
            w = 96f,
            h = 110f,
            kind = PlatformKind.CEILING_SLAM,
            triggerZone = Rect2D(235f, 180f, 140f, 260f),
            targetY = 330f,
            moveSpeed = 900f,
            slamRetractDelay = 0.55f,
            killsOnCrush = true,
            taunt = "PANCAKE TIME! Bait it first, genius.",
          ),
          // Slammer 2
          PlatformDef(
            id = "l4_slam2",
            x = 530f,
            y = 76f,
            w = 96f,
            h = 110f,
            kind = PlatformKind.CEILING_SLAM,
            triggerZone = Rect2D(475f, 180f, 140f, 260f),
            targetY = 330f,
            moveSpeed = 1040f,
            slamRetractDelay = 0.45f,
            killsOnCrush = true,
            taunt = "Bonk! Two out of two dentists recommend ducking.",
          ),
        ),
      spikes =
        listOf(
          SpikeDef(
            id = "l4_sp_1",
            x = 444f,
            y = 414f,
            w = 34f,
            h = 26f,
            hidden = false,
          ),
          SpikeDef(
            id = "l4_sp_2",
            x = 735f,
            y = 414f,
            w = 40f,
            h = 26f,
            hidden = true,
            triggerZone = Rect2D(660f, 300f, 80f, 140f),
            taunt = "Oh, you were focused on the ceiling? Haha!",
          ),
        ),
      doors =
        listOf(
          DoorDef(id = "l4_door", x = 885f, y = 384f),
        ),
      signs =
        listOf(
          SignHintDef(190f, 404f, "FREE HUGS ↑"),
        ),
    )

  private fun level5MoveAlong(): LevelDefinition =
    LevelDefinition(
      index = 4,
      name = "Move Along",
      paletteIndex = 4,
      spawnX = 56f,
      spawnY = 410f,
      startTaunt = "My platforms have commitment issues. Also, the door is totally real.",
      clearTaunt = "Okay, fine, you caught the plot twist.",
      platforms =
        listOf(
          PlatformDef("l5_start", 0f, 440f, 210f, 120f),
          PlatformDef(
            id = "l5_slide1",
            x = 260f,
            y = 440f,
            w = 100f,
            h = 28f,
            kind = PlatformKind.SLIDE_TRAP,
            triggerZone = Rect2D(195f, 300f, 95f, 140f),
            targetX = 345f,
            targetY = 440f,
            moveSpeed = 540f,
            taunt = "Scooch! Chase it if you can.",
          ),
          PlatformDef(
            id = "l5_slide2",
            x = 520f,
            y = 400f,
            w = 100f,
            h = 28f,
            kind = PlatformKind.SLIDE_TRAP,
            triggerZone = Rect2D(460f, 270f, 85f, 160f),
            targetX = 590f,
            targetY = 400f,
            moveSpeed = 560f,
            taunt = "Oops, butterfingers!",
          ),
          PlatformDef("l5_end", 760f, 440f, 240f, 120f),
          // Upper ledge holding the REAL portal revealed after touching fake door
          PlatformDef("l5_top", 830f, 310f, 140f, 24f),
          PlatformDef("l5_left", 0f, 0f, 20f, 440f),
          PlatformDef("l5_right", 980f, 0f, 20f, 440f),
          PlatformDef("l5_ceil", 0f, 0f, 1000f, 36f),
        ),
      bouncePads =
        listOf(
          BouncePadDef("l5_pad", 772f, 426f, w = 44f, h = 14f, launchVy = 760f),
        ),
      spikes =
        listOf(
          SpikeDef(
            id = "l5_sp_fake",
            x = 842f,
            y = 414f,
            w = 34f,
            h = 26f,
            hidden = true,
            taunt = "Cardboard door bonus trap!",
          ),
        ),
      doors =
        listOf(
          DoorDef(
            id = "l5_fake",
            x = 900f,
            y = 384f,
            isFake = true,
            fakeBounceVx = -310f,
            fakeBounceVy = -350f,
            fakeTaunt = "SIKE! That door was painted on drywall. Look up!",
            popsSpikeIdsOnFake = listOf("l5_sp_fake"),
          ),
          DoorDef(
            id = "l5_real",
            x = 885f,
            y = 254f,
            initiallyHidden = true,
            revealOnDoorId = "l5_fake",
          ),
        ),
    )
}
