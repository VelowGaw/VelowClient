# Existing stack JFR attribution

historical-52bb-before-cape-only

Source: 52bbd9ca8907f780e15d459ab1158a8fef83944b
JAR SHA-256: d7c0f8589de6e27a8f6dc7f4f8f30406475efea799ff54314f33f6e4142f4daf

The input label identifies its revision and cosmetic scope. This job processes existing evidence only.

| Event | In phase | Render thread | With retained method | Missing stack | Truncated stack | Known weight bytes | Missing weights |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| jdk.ExecutionSample | 2759 | 2335 | 29 | 0 | 0 | None | 0 |
| jdk.NativeMethodSample | 27290 | 8583 | 0 | 0 | 0 | None | 0 |
| jdk.ObjectAllocationSample | 27584 | 24472 | 0 | 0 | 0 | 13615871488 | 0 |

## jdk.ExecutionSample — retained inclusive observations

| Method | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| io.github.velowgaw.velow.Optimizer.stackCopies(Lnet/minecraft/class_1542;I)I | 12 | None | 0 |
| io.github.velowgaw.velow.Optimizer.skip(Lnet/minecraft/class_1297;DDD)Z | 11 | None | 0 |
| io.github.velowgaw.velow.modules.Modules.enabled(Lio/github/velowgaw/velow/modules/Modules$Feature;)Z | 3 | None | 0 |
| io.github.velowgaw.velow.ClientTools$$Lambda.0x00007f166ccb15a0.onHudRender(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V | 1 | None | 0 |
| io.github.velowgaw.velow.ClientTools.lambda$init$0(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V | 1 | None | 0 |
| io.github.velowgaw.velow.ClientTools.tick(Lnet/minecraft/class_310;)V | 1 | None | 0 |
| io.github.velowgaw.velow.Optimizer.beginFrame()V | 1 | None | 0 |
| io.github.velowgaw.velow.SpatialIndex.begin()V | 1 | None | 0 |
| io.github.velowgaw.velow.SpatialIndex.duplicate(Ljava/lang/Object;IIIII)Z | 1 | None | 0 |
| io.github.velowgaw.velow.SpatialIndex.duplicate(Ljava/lang/Object;IIIIIZ)Z | 1 | None | 0 |
| io.github.velowgaw.velow.VelowClient$$Lambda.0x00007f166ccbe000.onEndTick(Lnet/minecraft/class_310;)V | 1 | None | 0 |
| io.github.velowgaw.velow.VelowClient.tick(Lnet/minecraft/class_310;)V | 1 | None | 0 |
| io.github.velowgaw.velow.modules.Modules.anyEnabled()Z | 1 | None | 0 |
| io.github.velowgaw.velow.ui.HudOverlay.render(Lnet/minecraft/class_332;)V | 1 | None | 0 |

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
| java.lang.ThreadLocal.get(Ljava/lang/Thread;)Ljava/lang/Object; | 619 | None | 0 |
| net.minecraft.class_3215.method_12121(IILnet/minecraft/class_2806;Z)Lnet/minecraft/class_2791; | 309 | None | 0 |
| net.minecraft.class_4588.method_22919(Lnet/minecraft/class_4587$class_4665;Lnet/minecraft/class_777;FFFFII)V | 162 | None | 0 |
| java.lang.ThreadLocal$ThreadLocalMap.getEntry(Ljava/lang/ThreadLocal;)Ljava/lang/ThreadLocal$ThreadLocalMap$Entry; | 133 | None | 0 |
| java.util.ArrayDeque.addLast(Ljava/lang/Object;)V | 106 | None | 0 |
| org.joml.Matrix4f.rotate(Lorg/joml/Quaternionfc;Lorg/joml/Matrix4f;)Lorg/joml/Matrix4f; | 99 | None | 0 |
| net.minecraft.class_638.method_2943(IIIILnet/minecraft/class_5819;Lnet/minecraft/class_2248;Lnet/minecraft/class_2338$class_2339;)V | 77 | None | 0 |
| net.minecraft.class_761.method_62207(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597$class_4598;Lnet/minecraft/class_4184;Lnet/minecraft/class_9779;Ljava/util/List;)V | 72 | None | 0 |
| net.minecraft.class_9323$class_9324$class_9325.method_57829(Lnet/minecraft/class_9331;)Ljava/lang/Object; | 51 | None | 0 |
| net.minecraft.class_7927$$Lambda.0x00007f166d2c3958.accept(Ljava/lang/Object;)Lnet/minecraft/class_7927$class_7928; | 38 | None | 0 |
| java.util.HashMap.getNode(Ljava/lang/Object;)Ljava/util/HashMap$Node; | 30 | None | 0 |
| net.minecraft.class_7764$class_4728.method_24128(IILnet/minecraft/class_7764$class_7765;)V | 24 | None | 0 |
| com.google.common.collect.Iterators$1.hasNext()Z | 23 | None | 0 |
| net.minecraft.class_6566.method_43048(I)I | 22 | None | 0 |
| net.minecraft.class_5329.computeNext()Ljava/lang/Object; | 21 | None | 0 |
| net.minecraft.class_918.method_23181(Lnet/minecraft/class_4597;Lnet/minecraft/class_1921;ZZ)Lnet/minecraft/class_4588; | 20 | None | 0 |
| org.joml.Matrix3f.rotate(Lorg/joml/Quaternionfc;Lorg/joml/Matrix3f;)Lorg/joml/Matrix3f; | 20 | None | 0 |
| net.minecraft.class_6564.method_12288(I)Ljava/lang/Object; | 18 | None | 0 |
| net.minecraft.class_5820.method_43156(I)I | 17 | None | 0 |
| com.google.common.collect.RegularImmutableMap.get(Ljava/lang/Object;[Lcom/google/common/collect/ImmutableMapEntry;I)Ljava/lang/Object; | 16 | None | 0 |

## jdk.ExecutionSample — all_inclusive

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| java.lang.invoke.LambdaForm$DMH.0x00007f166c0dc400.invokeStaticInit(Ljava/lang/Object;Ljava/lang/Object;)V | 2335 | None | 0 |
| java.lang.invoke.LambdaForm$MH.0x00007f166c260c00.invokeExact_MT(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V | 2335 | None | 0 |
| net.fabricmc.loader.impl.game.minecraft.MinecraftGameProvider.launch(Ljava/lang/ClassLoader;)V | 2335 | None | 0 |
| net.fabricmc.loader.impl.launch.knot.Knot.launch([Ljava/lang/String;Lnet/fabricmc/api/EnvType;)V | 2335 | None | 0 |
| net.fabricmc.loader.impl.launch.knot.KnotClient.main([Ljava/lang/String;)V | 2335 | None | 0 |
| net.minecraft.class_310.method_1514()V | 2335 | None | 0 |
| net.minecraft.client.main.Main.main([Ljava/lang/String;)V | 2335 | None | 0 |
| net.minecraft.class_310.method_1523(Z)V | 2330 | None | 0 |
| net.minecraft.class_757.method_3192(Lnet/minecraft/class_9779;Z)V | 1725 | None | 0 |
| net.minecraft.class_757.method_3188(Lnet/minecraft/class_9779;)V | 1683 | None | 0 |
| net.minecraft.class_761.method_22710(Lnet/minecraft/class_9922;Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lnet/minecraft/class_757;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V | 1639 | None | 0 |
| net.minecraft.class_9909.method_61910(Lnet/minecraft/class_9922;Lnet/minecraft/class_9909$class_9912;)V | 1481 | None | 0 |
| net.minecraft.class_761$$Lambda.0x00007f166d328430.run()V | 1445 | None | 0 |
| net.minecraft.class_761.method_62214(Lnet/minecraft/class_9958;Lnet/minecraft/class_9779;Lnet/minecraft/class_4184;Lnet/minecraft/class_3695;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;ZLnet/minecraft/class_4604;Lnet/minecraft/class_9925;)V | 1445 | None | 0 |
| net.minecraft.class_761.method_62207(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597$class_4598;Lnet/minecraft/class_4184;Lnet/minecraft/class_9779;Ljava/util/List;)V | 1416 | None | 0 |
| net.minecraft.class_761.method_22977(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;)V | 1343 | None | 0 |
| net.minecraft.class_898.method_62424(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V | 1305 | None | 0 |
| net.minecraft.class_898.method_3954(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;ILnet/minecraft/class_897;)V | 1304 | None | 0 |
| net.minecraft.class_916.method_3936(Lnet/minecraft/class_10017;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V | 1141 | None | 0 |
| net.minecraft.class_916.method_3996(Lnet/minecraft/class_10039;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V | 1141 | None | 0 |

## jdk.NativeMethodSample — sampled_top_frame

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| org.lwjgl.opengl.GL11C.nglDrawElements(IIIJ)V | 4299 | None | 0 |
| org.lwjgl.opengl.GL30C.glBlitFramebuffer(IIIIIIIIII)V | 2511 | None | 0 |
| org.lwjgl.system.JNI.invokePV(JJ)V | 1083 | None | 0 |
| org.lwjgl.system.JNI.invokeV(J)V | 484 | None | 0 |
| org.lwjgl.opengl.GL11C.glClear(I)V | 82 | None | 0 |
| org.lwjgl.opengl.GL11C.nglTexSubImage2D(IIIIIIIIJ)V | 46 | None | 0 |
| org.lwjgl.opengl.GL15C.nglBufferData(IJJI)V | 23 | None | 0 |
| org.lwjgl.opengl.GL30C.glBindVertexArray(I)V | 10 | None | 0 |
| org.lwjgl.opengl.GL20C.glUseProgram(I)V | 8 | None | 0 |
| org.lwjgl.opengl.GL11C.glEnable(I)V | 5 | None | 0 |
| org.lwjgl.opengl.GL20C.nglUniform1fv(IIJ)V | 4 | None | 0 |
| org.lwjgl.opengl.GL14C.glBlendFuncSeparate(IIII)V | 3 | None | 0 |
| org.lwjgl.opengl.GL20C.nglUniform3fv(IIJ)V | 3 | None | 0 |
| org.lwjgl.opengl.GL20C.nglUniform4fv(IIJ)V | 3 | None | 0 |
| org.lwjgl.opengl.GL30C.glBindFramebuffer(II)V | 3 | None | 0 |
| java.lang.ref.Reference.clear0()V | 2 | None | 0 |
| org.lwjgl.opengl.GL11C.glBindTexture(II)V | 2 | None | 0 |
| org.lwjgl.opengl.GL15C.glBindBuffer(II)V | 2 | None | 0 |
| org.lwjgl.opengl.GL20C.glUniform1i(II)V | 2 | None | 0 |
| org.lwjgl.opengl.GL20C.nglUniformMatrix4fv(IIZJ)V | 2 | None | 0 |

## jdk.NativeMethodSample — all_inclusive

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| java.lang.invoke.LambdaForm$DMH.0x00007f166c0dc400.invokeStaticInit(Ljava/lang/Object;Ljava/lang/Object;)V | 8583 | None | 0 |
| java.lang.invoke.LambdaForm$MH.0x00007f166c260c00.invokeExact_MT(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V | 8583 | None | 0 |
| net.fabricmc.loader.impl.game.minecraft.MinecraftGameProvider.launch(Ljava/lang/ClassLoader;)V | 8583 | None | 0 |
| net.fabricmc.loader.impl.launch.knot.Knot.launch([Ljava/lang/String;Lnet/fabricmc/api/EnvType;)V | 8583 | None | 0 |
| net.fabricmc.loader.impl.launch.knot.KnotClient.main([Ljava/lang/String;)V | 8583 | None | 0 |
| net.minecraft.class_310.method_1514()V | 8583 | None | 0 |
| net.minecraft.client.main.Main.main([Ljava/lang/String;)V | 8583 | None | 0 |
| net.minecraft.class_310.method_1523(Z)V | 8581 | None | 0 |
| net.minecraft.class_757.method_3192(Lnet/minecraft/class_9779;Z)V | 4423 | None | 0 |
| com.mojang.blaze3d.platform.GlStateManager._drawElements(IIIJ)V | 4299 | None | 0 |
| com.mojang.blaze3d.systems.RenderSystem.drawElements(III)V | 4299 | None | 0 |
| net.minecraft.class_291.method_35665()V | 4299 | None | 0 |
| org.lwjgl.opengl.GL11.glDrawElements(IIIJ)V | 4299 | None | 0 |
| org.lwjgl.opengl.GL11C.glDrawElements(IIIJ)V | 4299 | None | 0 |
| org.lwjgl.opengl.GL11C.nglDrawElements(IIIJ)V | 4299 | None | 0 |
| net.minecraft.class_291.method_34427(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/class_5944;)V | 2946 | None | 0 |
| net.minecraft.class_286.method_43433(Lnet/minecraft/class_9801;)V | 2941 | None | 0 |
| net.minecraft.class_276.method_1237(II)V | 2512 | None | 0 |
| com.mojang.blaze3d.platform.GlStateManager._glBlitFrameBuffer(IIIIIIIIII)V | 2511 | None | 0 |
| org.lwjgl.opengl.GL30.glBlitFramebuffer(IIIIIIIIII)V | 2511 | None | 0 |

## jdk.ObjectAllocationSample — sampled_top_frame

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| net.minecraft.class_4588.method_22919(Lnet/minecraft/class_4587$class_4665;Lnet/minecraft/class_777;FFFFII)V | 7759 | 4290864736 | 0 |
| net.minecraft.class_4587$class_4665.<init>(Lnet/minecraft/class_4587$class_4665;)V | 6223 | 3460894064 | 0 |
| com.google.common.collect.Iterators.singletonIterator(Ljava/lang/Object;)Lcom/google/common/collect/UnmodifiableIterator; | 2867 | 1599644472 | 0 |
| net.minecraft.class_4587.method_22903()V | 1211 | 676471272 | 0 |
| net.minecraft.class_5820.<init>(J)V | 1160 | 644926312 | 0 |
| net.minecraft.class_2350.values()[Lnet/minecraft/class_2350; | 928 | 513104912 | 0 |
| net.minecraft.class_804.method_23075(ZLnet/minecraft/class_4587;)V | 666 | 368615328 | 0 |
| net.minecraft.class_243.method_1031(DDD)Lnet/minecraft/class_243; | 653 | 367297848 | 0 |
| java.lang.invoke.DirectMethodHandle.allocateInstance(Ljava/lang/Object;)Ljava/lang/Object; | 513 | 292795904 | 0 |
| net.minecraft.class_5819.method_43049(J)Lnet/minecraft/class_5819; | 449 | 245711448 | 0 |
| net.minecraft.class_243.method_24457(I)Lnet/minecraft/class_243; | 413 | 234664696 | 0 |
| net.minecraft.class_243.method_18805(DDD)Lnet/minecraft/class_243; | 209 | 117307376 | 0 |
| net.minecraft.class_2338.method_49637(DDD)Lnet/minecraft/class_2338; | 190 | 105670320 | 0 |
| net.minecraft.class_1297.method_5836(F)Lnet/minecraft/class_243; | 186 | 100739840 | 0 |
| net.minecraft.class_7833.method_46352(F)Lorg/joml/Quaternionf; | 181 | 100808800 | 0 |
| net.minecraft.class_898.method_23166(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;Lnet/minecraft/class_10017;FFLnet/minecraft/class_4538;F)V | 164 | 94545544 | 0 |
| jdk.internal.misc.Unsafe.allocateUninitializedArray(Ljava/lang/Class;I)Ljava/lang/Object; | 119 | 72039960 | 0 |
| java.lang.StringConcatHelper.newString([BJ)Ljava/lang/String; | 111 | 62928896 | 0 |
| net.minecraft.class_259.method_31943(DDDDDD)Lnet/minecraft/class_265; | 26 | 16437176 | 0 |
| java.util.BitSet.initWords(I)V | 23 | 13715320 | 0 |

## jdk.ObjectAllocationSample — all_inclusive

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| java.lang.invoke.LambdaForm$DMH.0x00007f166c0dc400.invokeStaticInit(Ljava/lang/Object;Ljava/lang/Object;)V | 24472 | 13615871488 | 0 |
| java.lang.invoke.LambdaForm$MH.0x00007f166c260c00.invokeExact_MT(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V | 24472 | 13615871488 | 0 |
| net.fabricmc.loader.impl.game.minecraft.MinecraftGameProvider.launch(Ljava/lang/ClassLoader;)V | 24472 | 13615871488 | 0 |
| net.fabricmc.loader.impl.launch.knot.Knot.launch([Ljava/lang/String;Lnet/fabricmc/api/EnvType;)V | 24472 | 13615871488 | 0 |
| net.fabricmc.loader.impl.launch.knot.KnotClient.main([Ljava/lang/String;)V | 24472 | 13615871488 | 0 |
| net.minecraft.class_310.method_1514()V | 24472 | 13615871488 | 0 |
| net.minecraft.client.main.Main.main([Ljava/lang/String;)V | 24472 | 13615871488 | 0 |
| net.minecraft.class_310.method_1523(Z)V | 24470 | 13614824096 | 0 |
| net.minecraft.class_757.method_3192(Lnet/minecraft/class_9779;Z)V | 23782 | 13221450576 | 0 |
| net.minecraft.class_757.method_3188(Lnet/minecraft/class_9779;)V | 23665 | 13155026200 | 0 |
| net.minecraft.class_761.method_22710(Lnet/minecraft/class_9922;Lnet/minecraft/class_9779;ZLnet/minecraft/class_4184;Lnet/minecraft/class_757;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V | 23519 | 13071885368 | 0 |
| net.minecraft.class_9909.method_61910(Lnet/minecraft/class_9922;Lnet/minecraft/class_9909$class_9912;)V | 22549 | 12521343152 | 0 |
| net.minecraft.class_761$$Lambda.0x00007f166d328430.run()V | 22032 | 12226181224 | 0 |
| net.minecraft.class_761.method_62214(Lnet/minecraft/class_9958;Lnet/minecraft/class_9779;Lnet/minecraft/class_4184;Lnet/minecraft/class_3695;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;Lnet/minecraft/class_9925;ZLnet/minecraft/class_4604;Lnet/minecraft/class_9925;)V | 22032 | 12226181224 | 0 |
| net.minecraft.class_761.method_22977(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;)V | 21930 | 12168341896 | 0 |
| net.minecraft.class_761.method_62207(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597$class_4598;Lnet/minecraft/class_4184;Lnet/minecraft/class_9779;Ljava/util/List;)V | 21930 | 12168341896 | 0 |
| net.minecraft.class_898.method_3954(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;ILnet/minecraft/class_897;)V | 21580 | 11978075680 | 0 |
| net.minecraft.class_898.method_62424(Lnet/minecraft/class_1297;DDDFLnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V | 21580 | 11978075680 | 0 |
| net.minecraft.class_916.method_3936(Lnet/minecraft/class_10017;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V | 20637 | 11444640984 | 0 |
| net.minecraft.class_916.method_3996(Lnet/minecraft/class_10039;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V | 20637 | 11444640984 | 0 |

## jdk.ObjectAllocationSample — allocated_classes

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| org.joml.Matrix4f | 4054 | 2261567320 | 0 |
| [I | 3956 | 2196950008 | 0 |
| [F | 3807 | 2096533168 | 0 |
| com.google.common.collect.Iterators$SingletonIterator | 2867 | 1599644472 | 0 |
| org.joml.Matrix3f | 2202 | 1217656416 | 0 |
| net.minecraft.class_243 | 1473 | 827228888 | 0 |
| net.minecraft.class_4587$class_4665 | 1215 | 678566080 | 0 |
| [Lnet.minecraft.class_2350; | 928 | 513104912 | 0 |
| org.joml.Quaternionf | 859 | 476978288 | 0 |
| net.minecraft.class_6672 | 616 | 346852856 | 0 |
| java.util.concurrent.atomic.AtomicLong | 544 | 298073456 | 0 |
| net.minecraft.class_638$$Lambda.0x00007f166d31acb8 | 486 | 277313672 | 0 |
| net.minecraft.class_5820 | 449 | 245711448 | 0 |
| net.minecraft.class_2338 | 193 | 107241424 | 0 |
| net.minecraft.class_2338$class_2339 | 136 | 79496496 | 0 |
| [B | 120 | 72459232 | 0 |
| java.lang.String | 111 | 62928896 | 0 |
| [Ljava.lang.Object; | 35 | 21274640 | 0 |
| org.spongepowered.asm.mixin.injection.callback.CallbackInfo | 33 | 17667584 | 0 |
| [J | 30 | 17380504 | 0 |

## All phase denominators

| Case | Repetition | Phase | Enabled | Execution | Native | Allocation |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| STACKS | 1 | 0 | 0 | 190 | 395 | 1592 |
| STACKS | 1 | 1 | 1 | 95 | 346 | 746 |
| STACKS | 1 | 2 | 1 | 105 | 349 | 743 |
| STACKS | 1 | 3 | 0 | 118 | 364 | 1610 |
| STACKS | 2 | 0 | 0 | 137 | 372 | 1610 |
| STACKS | 2 | 1 | 1 | 79 | 343 | 753 |
| STACKS | 2 | 2 | 1 | 85 | 343 | 750 |
| STACKS | 2 | 3 | 0 | 120 | 375 | 1612 |
| STACKS | 3 | 0 | 0 | 135 | 381 | 1619 |
| STACKS | 3 | 1 | 1 | 93 | 351 | 764 |
| STACKS | 3 | 2 | 1 | 92 | 345 | 757 |
| STACKS | 3 | 3 | 0 | 131 | 369 | 1614 |
| BOOST | 1 | 0 | 0 | 124 | 369 | 1612 |
| BOOST | 1 | 1 | 1 | 41 | 330 | 101 |
| BOOST | 1 | 2 | 1 | 35 | 332 | 100 |
| BOOST | 1 | 3 | 0 | 129 | 374 | 1618 |
| BOOST | 2 | 0 | 0 | 132 | 366 | 1619 |
| BOOST | 2 | 1 | 1 | 33 | 327 | 100 |
| BOOST | 2 | 2 | 1 | 28 | 324 | 98 |
| BOOST | 2 | 3 | 0 | 131 | 366 | 1618 |
| BOOST | 3 | 0 | 0 | 129 | 371 | 1625 |
| BOOST | 3 | 1 | 1 | 29 | 347 | 98 |
| BOOST | 3 | 2 | 1 | 32 | 351 | 102 |
| BOOST | 3 | 3 | 0 | 112 | 393 | 1611 |

## Measurement limits

- Execution/native counts are sampled stack observations, not CPU milliseconds or frame counts.
- Allocation weights are recorded JFR sample weights in bytes, not exact per-method allocated totals.
- Inclusive methods overlap: do not add rows together. Recursive repeats count once per event.
- First-retained means nearest retained source method in the sampled stack, not an exclusive profiler.
- Missing thread/stack/weight and truncated stacks remain explicit. All zero-count phases remain.
- Retained class matching excludes retired accessories and smoke drivers; merged mixins remain unmapped.
- Profile samples are instrumented and are never pooled with timing-mode frame measurements.
- Software-CI data proves no physical-device FPS; the input source determines its cosmetic scope.
