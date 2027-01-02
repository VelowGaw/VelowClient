# Existing stack JFR attribution

cape-only-4ff-current-production

Source: 4ffacfb4bec3c04c4f6fcecc04a7d5f348096c6b
JAR SHA-256: 0fb5b1bc89be48364277b00f2d52fa753e31c51286de40c5e7f7a256c3bc82d8

The input label identifies its revision and cosmetic scope. This job processes existing evidence only.

| Event | In phase | Render thread | With retained method | Missing stack | Truncated stack | Known weight bytes | Missing weights |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| jdk.ExecutionSample | 2705 | 2279 | 33 | 0 | 0 | None | 0 |
| jdk.NativeMethodSample | 28205 | 8930 | 0 | 0 | 0 | None | 0 |
| jdk.ObjectAllocationSample | 27091 | 24326 | 0 | 0 | 0 | 13622863616 | 0 |

## jdk.ExecutionSample — retained inclusive observations

| Method | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| io.github.velowgaw.velow.Optimizer.skip(Lnet/minecraft/class_1297;DDD)Z | 22 | None | 0 |
| io.github.velowgaw.velow.ClientTools$$Lambda.0x00007f4640cb6860.onHudRender(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V | 2 | None | 0 |
| io.github.velowgaw.velow.ClientTools.lambda$init$0(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V | 2 | None | 0 |
| io.github.velowgaw.velow.Optimizer.stackCopies(Lnet/minecraft/class_1542;I)I | 2 | None | 0 |
| io.github.velowgaw.velow.modules.Modules.cape(Ljava/lang/Object;Ljava/lang/Object;)Lio/github/velowgaw/velow/modules/Modules$Cape; | 2 | None | 0 |
| io.github.velowgaw.velow.modules.Modules.enabled(Lio/github/velowgaw/velow/modules/Modules$Feature;)Z | 2 | None | 0 |
| io.github.velowgaw.velow.ui.HudOverlay.render(Lnet/minecraft/class_332;)V | 2 | None | 0 |
| io.github.velowgaw.velow.BadgeClientPackets.send(Z)Z | 1 | None | 0 |
| io.github.velowgaw.velow.BadgeClientPackets.supported()Z | 1 | None | 0 |
| io.github.velowgaw.velow.Badges.tick(Lnet/minecraft/class_310;)V | 1 | None | 0 |
| io.github.velowgaw.velow.RenderBudget.workTier()I | 1 | None | 0 |
| io.github.velowgaw.velow.Settings.enabled(Lio/github/velowgaw/velow/Settings$Option;)Z | 1 | None | 0 |
| io.github.velowgaw.velow.Settings.get(Lio/github/velowgaw/velow/Settings$Option;)I | 1 | None | 0 |
| io.github.velowgaw.velow.StackData.plain(Lnet/minecraft/class_1799;)Z | 1 | None | 0 |
| io.github.velowgaw.velow.VelowClient$$Lambda.0x00007f4640d00a80.onEndTick(Lnet/minecraft/class_310;)V | 1 | None | 0 |
| io.github.velowgaw.velow.VelowClient.tick(Lnet/minecraft/class_310;)V | 1 | None | 0 |
| io.github.velowgaw.velow.modules.CosmeticSettings.selected(Lio/github/velowgaw/velow/modules/CosmeticCatalog$Slot;)Lio/github/velowgaw/velow/modules/CosmeticCatalog$Item; | 1 | None | 0 |
| io.github.velowgaw.velow.modules.Modules.cape()Lio/github/velowgaw/velow/modules/Modules$Cape; | 1 | None | 0 |

## jdk.NativeMethodSample — retained inclusive observations

| Method | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| No retained method observed | 0 | unknown | 0 |

## jdk.ObjectAllocationSample — retained inclusive observations

| Method | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| No retained method observed | 0 | unknown | 0 |

## jdk.ExecutionSample — sampled_top_frame

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| java.lang.ThreadLocal.get(Ljava/lang/Thread;)Ljava/lang/Object; | 456 | None | 0 |
| net.minecraft.class_4543.method_22393(Lnet/minecraft/class_2338;)Lnet/minecraft/class_6880; | 384 | None | 0 |
| net.minecraft.class_4588.method_22919(Lnet/minecraft/class_4587$class_4665;Lnet/minecraft/class_777;FFFFII)V | 159 | None | 0 |
| net.minecraft.class_5820.method_43156(I)I | 100 | None | 0 |
| org.joml.Matrix4f.rotate(Lorg/joml/Quaternionfc;Lorg/joml/Matrix4f;)Lorg/joml/Matrix4f; | 97 | None | 0 |
| net.minecraft.class_3215.method_12121(IILnet/minecraft/class_2806;Z)Lnet/minecraft/class_2791; | 93 | None | 0 |
| java.lang.ThreadLocal$ThreadLocalMap.getEntry(Ljava/lang/ThreadLocal;)Ljava/lang/ThreadLocal$ThreadLocalMap$Entry; | 83 | None | 0 |
| net.minecraft.class_761.method_62211(Lnet/minecraft/class_4184;Lnet/minecraft/class_4604;Ljava/util/List;)Z | 60 | None | 0 |
| net.minecraft.class_9323$class_9324$class_9325.method_57829(Lnet/minecraft/class_9331;)Ljava/lang/Object; | 53 | None | 0 |
| net.minecraft.class_761.method_62207(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597$class_4598;Lnet/minecraft/class_4184;Lnet/minecraft/class_9779;Ljava/util/List;)V | 51 | None | 0 |
| net.minecraft.class_638.method_2943(IIIILnet/minecraft/class_5819;Lnet/minecraft/class_2248;Lnet/minecraft/class_2338$class_2339;)V | 42 | None | 0 |
| com.google.common.collect.Iterators$1.next()Ljava/lang/Object; | 32 | None | 0 |
| net.minecraft.class_5572.method_31765(Lnet/minecraft/class_238;Lnet/minecraft/class_7927;)Lnet/minecraft/class_7927$class_7928; | 32 | None | 0 |
| net.minecraft.class_7764$class_4728.method_24128(IILnet/minecraft/class_7764$class_7765;)V | 26 | None | 0 |
| net.minecraft.class_5329.computeNext()Ljava/lang/Object; | 23 | None | 0 |
| java.util.HashMap.getNode(Ljava/lang/Object;)Ljava/util/HashMap$Node; | 21 | None | 0 |
| net.minecraft.class_4604.method_23089(DDDDDD)I | 20 | None | 0 |
| net.minecraft.class_6566.method_43048(I)I | 17 | None | 0 |
| java.util.ArrayList.grow(I)[Ljava/lang/Object; | 16 | None | 0 |
| net.minecraft.class_4538.method_22342(IILnet/minecraft/class_2806;)Lnet/minecraft/class_2791; | 16 | None | 0 |

## jdk.ExecutionSample — all_inclusive

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| java.lang.invoke.LambdaForm$DMH.0x00007f46400dc400.invokeStaticInit(Ljava/lang/Object;Ljava/lang/Object;)V | 2278 | None | 0 |
| java.lang.invoke.LambdaForm$MH.0x00007f4640260c00.invokeExact_MT(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V | 2278 | None | 0 |
| net.fabricmc.loader.impl.game.minecraft.MinecraftGameProvider.launch(Ljava/lang/ClassLoader;)V | 2278 | None | 0 |
| net.fabricmc.loader.impl.launch.knot.Knot.launch([Ljava/lang/String;Lnet/fabricmc/api/EnvType;)V | 2278 | None | 0 |
| net.fabricmc.loader.impl.launch.knot.KnotClient.main([Ljava/lang/String;)V | 2278 | None | 0 |
| net.minecraft.class_310.method_1514()V | 2278 | None | 0 |
| net.minecraft.client.main.Main.main([Ljava/lang/String;)V | 2278 | None | 0 |
| net.minecraft.class_310.method_1523(Z)V | 2275 | None | 0 |
| net.minecraft.class_757.method_3192(Lnet/minecraft/class_9779;Z)V | 1476 | None | 0 |
| net.minecraft.class_757.method_3188(Lnet/minecraft/class_9779;)V | 1441 | None | 0 |
| net.minecraft.class_761.method_22710(Lnet/minecraft/class_9922;Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lnet/minecraft/class_757;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V | 1386 | None | 0 |
| net.minecraft.class_9909.method_61910(Lnet/minecraft/class_9922;Lnet/minecraft/class_9909$class_9912;)V | 1129 | None | 0 |
| net.minecraft.class_761$$Lambda.0x00007f4641353398.run()V | 1090 | None | 0 |
| net.minecraft.class_761.method_62214(Lnet/minecraft/class_9958;Lnet/minecraft/class_9779;Lnet/minecraft/class_4184;Lnet/minecraft/class_3695;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;ZLnet/minecraft/class_4604;Lnet/minecraft/class_9925;)V | 1089 | None | 0 |
| net.minecraft.class_761.method_62207(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597$class_4598;Lnet/minecraft/class_4184;Lnet/minecraft/class_9779;Ljava/util/List;)V | 1043 | None | 0 |
| net.minecraft.class_761.method_22977(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;)V | 988 | None | 0 |
| net.minecraft.class_898.method_62424(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V | 956 | None | 0 |
| net.minecraft.class_898.method_3954(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;ILnet/minecraft/class_897;)V | 954 | None | 0 |
| net.minecraft.class_916.method_3936(Lnet/minecraft/class_10017;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V | 867 | None | 0 |
| net.minecraft.class_916.method_3996(Lnet/minecraft/class_10039;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V | 867 | None | 0 |

## jdk.NativeMethodSample — sampled_top_frame

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| org.lwjgl.opengl.GL11C.nglDrawElements(IIIJ)V | 4499 | None | 0 |
| org.lwjgl.opengl.GL30C.glBlitFramebuffer(IIIIIIIIII)V | 2611 | None | 0 |
| org.lwjgl.system.JNI.invokePV(JJ)V | 1094 | None | 0 |
| org.lwjgl.system.JNI.invokeV(J)V | 539 | None | 0 |
| org.lwjgl.opengl.GL11C.glClear(I)V | 65 | None | 0 |
| org.lwjgl.opengl.GL11C.nglTexSubImage2D(IIIIIIIIJ)V | 47 | None | 0 |
| org.lwjgl.opengl.GL15C.nglBufferData(IJJI)V | 31 | None | 0 |
| org.lwjgl.opengl.GL30C.glBindVertexArray(I)V | 8 | None | 0 |
| org.lwjgl.opengl.GL30C.glBindFramebuffer(II)V | 7 | None | 0 |
| org.lwjgl.opengl.GL20C.glUseProgram(I)V | 4 | None | 0 |
| org.lwjgl.opengl.GL11C.glBindTexture(II)V | 3 | None | 0 |
| org.lwjgl.opengl.GL11C.glDisable(I)V | 3 | None | 0 |
| org.lwjgl.opengl.GL20C.nglUniform4fv(IIJ)V | 3 | None | 0 |
| org.lwjgl.opengl.GL13C.glActiveTexture(I)V | 2 | None | 0 |
| org.lwjgl.opengl.GL14C.glBlendFuncSeparate(IIII)V | 2 | None | 0 |
| org.lwjgl.opengl.GL20C.glUniform1i(II)V | 2 | None | 0 |
| org.lwjgl.opengl.GL20C.nglUniform1iv(IIJ)V | 2 | None | 0 |
| org.lwjgl.opengl.GL20C.nglUniform3fv(IIJ)V | 2 | None | 0 |
| org.lwjgl.opengl.GL20C.nglUniformMatrix4fv(IIZJ)V | 2 | None | 0 |
| java.lang.ref.Reference.clear0()V | 1 | None | 0 |

## jdk.NativeMethodSample — all_inclusive

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| java.lang.invoke.LambdaForm$DMH.0x00007f46400dc400.invokeStaticInit(Ljava/lang/Object;Ljava/lang/Object;)V | 8930 | None | 0 |
| java.lang.invoke.LambdaForm$MH.0x00007f4640260c00.invokeExact_MT(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V | 8930 | None | 0 |
| net.fabricmc.loader.impl.game.minecraft.MinecraftGameProvider.launch(Ljava/lang/ClassLoader;)V | 8930 | None | 0 |
| net.fabricmc.loader.impl.launch.knot.Knot.launch([Ljava/lang/String;Lnet/fabricmc/api/EnvType;)V | 8930 | None | 0 |
| net.fabricmc.loader.impl.launch.knot.KnotClient.main([Ljava/lang/String;)V | 8930 | None | 0 |
| net.minecraft.class_310.method_1514()V | 8930 | None | 0 |
| net.minecraft.client.main.Main.main([Ljava/lang/String;)V | 8930 | None | 0 |
| net.minecraft.class_310.method_1523(Z)V | 8929 | None | 0 |
| net.minecraft.class_757.method_3192(Lnet/minecraft/class_9779;Z)V | 4613 | None | 0 |
| com.mojang.blaze3d.platform.GlStateManager._drawElements(IIIJ)V | 4499 | None | 0 |
| com.mojang.blaze3d.systems.RenderSystem.drawElements(III)V | 4499 | None | 0 |
| net.minecraft.class_291.method_35665()V | 4499 | None | 0 |
| org.lwjgl.opengl.GL11.glDrawElements(IIIJ)V | 4499 | None | 0 |
| org.lwjgl.opengl.GL11C.glDrawElements(IIIJ)V | 4499 | None | 0 |
| org.lwjgl.opengl.GL11C.nglDrawElements(IIIJ)V | 4499 | None | 0 |
| net.minecraft.class_291.method_34427(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/class_5944;)V | 3158 | None | 0 |
| net.minecraft.class_286.method_43433(Lnet/minecraft/class_9801;)V | 3155 | None | 0 |
| net.minecraft.class_276.method_1233(II)V | 2681 | None | 0 |
| net.minecraft.class_761.method_3254()V | 2681 | None | 0 |
| net.minecraft.class_276.method_1237(II)V | 2612 | None | 0 |

## jdk.ObjectAllocationSample — sampled_top_frame

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| net.minecraft.class_4588.method_22919(Lnet/minecraft/class_4587$class_4665;Lnet/minecraft/class_777;FFFFII)V | 7595 | 4245510272 | 0 |
| net.minecraft.class_4587$class_4665.<init>(Lnet/minecraft/class_4587$class_4665;)V | 6529 | 3639569296 | 0 |
| com.google.common.collect.Iterators.singletonIterator(Ljava/lang/Object;)Lcom/google/common/collect/UnmodifiableIterator; | 2737 | 1524476424 | 0 |
| net.minecraft.class_4587.method_22903()V | 1157 | 653362176 | 0 |
| net.minecraft.class_5820.<init>(J)V | 1151 | 649639312 | 0 |
| net.minecraft.class_2350.values()[Lnet/minecraft/class_2350; | 841 | 474172424 | 0 |
| net.minecraft.class_804.method_23075(ZLnet/minecraft/class_4587;)V | 704 | 392810400 | 0 |
| net.minecraft.class_243.method_1031(DDD)Lnet/minecraft/class_243; | 610 | 344287744 | 0 |
| java.lang.invoke.DirectMethodHandle.allocateInstance(Ljava/lang/Object;)Ljava/lang/Object; | 508 | 291484984 | 0 |
| net.minecraft.class_5819.method_43049(J)Lnet/minecraft/class_5819; | 445 | 254161592 | 0 |
| net.minecraft.class_243.method_24457(I)Lnet/minecraft/class_243; | 439 | 250096536 | 0 |
| net.minecraft.class_243.method_18805(DDD)Lnet/minecraft/class_243; | 230 | 127796056 | 0 |
| net.minecraft.class_1297.method_5836(F)Lnet/minecraft/class_243; | 229 | 126642064 | 0 |
| net.minecraft.class_2338.method_49637(DDD)Lnet/minecraft/class_2338; | 193 | 111156512 | 0 |
| net.minecraft.class_898.method_23166(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;Lnet/minecraft/class_10017;FFLnet/minecraft/class_4538;F)V | 159 | 86672192 | 0 |
| net.minecraft.class_7833.method_46352(F)Lorg/joml/Quaternionf; | 126 | 68907040 | 0 |
| jdk.internal.misc.Unsafe.allocateUninitializedArray(Ljava/lang/Class;I)Ljava/lang/Object; | 124 | 72518888 | 0 |
| java.lang.StringConcatHelper.newString([BJ)Ljava/lang/String; | 93 | 52047296 | 0 |
| net.minecraft.class_4587.method_22908(Ljava/util/ArrayDeque;)V | 27 | 14752392 | 0 |
| net.minecraft.class_238.method_1009(DDD)Lnet/minecraft/class_238; | 25 | 13716320 | 0 |

## jdk.ObjectAllocationSample — all_inclusive

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| java.lang.invoke.LambdaForm$DMH.0x00007f46400dc400.invokeStaticInit(Ljava/lang/Object;Ljava/lang/Object;)V | 24326 | 13622863616 | 0 |
| java.lang.invoke.LambdaForm$MH.0x00007f4640260c00.invokeExact_MT(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V | 24326 | 13622863616 | 0 |
| net.fabricmc.loader.impl.game.minecraft.MinecraftGameProvider.launch(Ljava/lang/ClassLoader;)V | 24326 | 13622863616 | 0 |
| net.fabricmc.loader.impl.launch.knot.Knot.launch([Ljava/lang/String;Lnet/fabricmc/api/EnvType;)V | 24326 | 13622863616 | 0 |
| net.fabricmc.loader.impl.launch.knot.KnotClient.main([Ljava/lang/String;)V | 24326 | 13622863616 | 0 |
| net.minecraft.class_310.method_1514()V | 24326 | 13622863616 | 0 |
| net.minecraft.client.main.Main.main([Ljava/lang/String;)V | 24326 | 13622863616 | 0 |
| net.minecraft.class_310.method_1523(Z)V | 24325 | 13622339920 | 0 |
| net.minecraft.class_757.method_3192(Lnet/minecraft/class_9779;Z)V | 23657 | 13238019312 | 0 |
| net.minecraft.class_757.method_3188(Lnet/minecraft/class_9779;)V | 23541 | 13172625504 | 0 |
| net.minecraft.class_761.method_22710(Lnet/minecraft/class_9922;Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lnet/minecraft/class_757;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V | 23379 | 13079413440 | 0 |
| net.minecraft.class_9909.method_61910(Lnet/minecraft/class_9922;Lnet/minecraft/class_9909$class_9912;)V | 22413 | 12535572256 | 0 |
| net.minecraft.class_761$$Lambda.0x00007f4641353398.run()V | 21889 | 12238824136 | 0 |
| net.minecraft.class_761.method_62214(Lnet/minecraft/class_9958;Lnet/minecraft/class_9779;Lnet/minecraft/class_4184;Lnet/minecraft/class_3695;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;ZLnet/minecraft/class_4604;Lnet/minecraft/class_9925;)V | 21889 | 12238824136 | 0 |
| net.minecraft.class_761.method_22977(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;)V | 21797 | 12185859704 | 0 |
| net.minecraft.class_761.method_62207(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597$class_4598;Lnet/minecraft/class_4184;Lnet/minecraft/class_9779;Ljava/util/List;)V | 21797 | 12185859704 | 0 |
| net.minecraft.class_898.method_3954(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;ILnet/minecraft/class_897;)V | 21402 | 11964826552 | 0 |
| net.minecraft.class_898.method_62424(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V | 21402 | 11964826552 | 0 |
| net.minecraft.class_916.method_3936(Lnet/minecraft/class_10017;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V | 20407 | 11413220144 | 0 |
| net.minecraft.class_916.method_3996(Lnet/minecraft/class_10039;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V | 20407 | 11413220144 | 0 |

## jdk.ObjectAllocationSample — allocated_classes

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| org.joml.Matrix4f | 4334 | 2417924888 | 0 |
| [I | 3968 | 2223679040 | 0 |
| [F | 3631 | 2024314704 | 0 |
| com.google.common.collect.Iterators$SingletonIterator | 2737 | 1524476424 | 0 |
| org.joml.Matrix3f | 2242 | 1246339264 | 0 |
| net.minecraft.class_243 | 1513 | 851964536 | 0 |
| net.minecraft.class_4587$class_4665 | 1159 | 654930608 | 0 |
| [Lnet.minecraft.class_2350; | 841 | 474172424 | 0 |
| org.joml.Quaternionf | 839 | 466130416 | 0 |
| net.minecraft.class_6672 | 623 | 351147544 | 0 |
| java.util.concurrent.atomic.AtomicLong | 528 | 298491768 | 0 |
| net.minecraft.class_638$$Lambda.0x00007f464134b1c8 | 481 | 276848088 | 0 |
| net.minecraft.class_5820 | 445 | 254161592 | 0 |
| net.minecraft.class_2338 | 196 | 113088624 | 0 |
| net.minecraft.class_2338$class_2339 | 128 | 69395128 | 0 |
| [B | 124 | 72518888 | 0 |
| java.lang.String | 93 | 52047296 | 0 |
| [Ljava.lang.Object; | 41 | 23072048 | 0 |
| org.spongepowered.asm.mixin.injection.callback.CallbackInfo | 34 | 18848184 | 0 |
| net.minecraft.class_238 | 30 | 16334712 | 0 |

## All phase denominators

| Case | Repetition | Phase | Enabled | Execution | Native | Allocation |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| STACKS | 1 | 0 | 0 | 159 | 406 | 1587 |
| STACKS | 1 | 1 | 1 | 84 | 361 | 728 |
| STACKS | 1 | 2 | 1 | 90 | 359 | 743 |
| STACKS | 1 | 3 | 0 | 130 | 386 | 1594 |
| STACKS | 2 | 0 | 0 | 119 | 385 | 1602 |
| STACKS | 2 | 1 | 1 | 83 | 360 | 743 |
| STACKS | 2 | 2 | 1 | 78 | 355 | 745 |
| STACKS | 2 | 3 | 0 | 114 | 385 | 1599 |
| STACKS | 3 | 0 | 0 | 137 | 381 | 1605 |
| STACKS | 3 | 1 | 1 | 85 | 365 | 758 |
| STACKS | 3 | 2 | 1 | 79 | 351 | 755 |
| STACKS | 3 | 3 | 0 | 129 | 393 | 1599 |
| BOOST | 1 | 0 | 0 | 114 | 384 | 1598 |
| BOOST | 1 | 1 | 1 | 39 | 341 | 102 |
| BOOST | 1 | 2 | 1 | 43 | 343 | 101 |
| BOOST | 1 | 3 | 0 | 116 | 379 | 1606 |
| BOOST | 2 | 0 | 0 | 112 | 385 | 1608 |
| BOOST | 2 | 1 | 1 | 54 | 339 | 93 |
| BOOST | 2 | 2 | 1 | 40 | 345 | 102 |
| BOOST | 2 | 3 | 0 | 104 | 390 | 1608 |
| BOOST | 3 | 0 | 0 | 152 | 404 | 1619 |
| BOOST | 3 | 1 | 1 | 41 | 372 | 102 |
| BOOST | 3 | 2 | 1 | 42 | 364 | 106 |
| BOOST | 3 | 3 | 0 | 135 | 397 | 1623 |

## Measurement limits

- Execution/native counts are sampled stack observations, not CPU milliseconds or frame counts.
- Allocation weights are recorded JFR sample weights in bytes, not exact per-method allocated totals.
- Inclusive methods overlap: do not add rows together. Recursive repeats count once per event.
- First-retained means nearest retained source method in the sampled stack, not an exclusive profiler.
- Missing thread/stack/weight and truncated stacks remain explicit. All zero-count phases remain.
- Retained class matching excludes retired accessories and smoke drivers; merged mixins remain unmapped.
- Profile samples are instrumented and are never pooled with timing-mode frame measurements.
- Software-CI data proves no physical-device FPS; the input source determines its cosmetic scope.
