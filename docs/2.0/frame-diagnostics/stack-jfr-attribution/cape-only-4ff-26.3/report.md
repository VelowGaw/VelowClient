# Existing stack JFR attribution

cape-only-4ff-current-production

Source: 4ffacfb4bec3c04c4f6fcecc04a7d5f348096c6b
JAR SHA-256: 0fb5b1bc89be48364277b00f2d52fa753e31c51286de40c5e7f7a256c3bc82d8

The input label identifies its revision and cosmetic scope. This job processes existing evidence only.

| Event | In phase | Render thread | With retained method | Missing stack | Truncated stack | Known weight bytes | Missing weights |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| jdk.ExecutionSample | 2759 | 1798 | 17 | 0 | 0 | None | 0 |
| jdk.NativeMethodSample | 21429 | 21422 | 0 | 0 | 0 | None | 0 |
| jdk.ObjectAllocationSample | 17828 | 10975 | 0 | 0 | 0 | 6541786448 | 0 |

## jdk.ExecutionSample — retained inclusive observations

| Method | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| io.github.velowgaw.velow.Optimizer.skip(Lnet/minecraft/world/entity/Entity;DDD)Z | 8 | None | 0 |
| io.github.velowgaw.velow.VelowClient$$Lambda.0x0000000040081ea8.onEndTick(Lnet/minecraft/client/Minecraft;)V | 5 | None | 0 |
| io.github.velowgaw.velow.VelowClient.tick(Lnet/minecraft/client/Minecraft;)V | 5 | None | 0 |
| io.github.velowgaw.velow.RenderBudget.frame(J)V | 2 | None | 0 |
| io.github.velowgaw.velow.Badges.tick(Lnet/minecraft/client/Minecraft;)V | 1 | None | 0 |
| io.github.velowgaw.velow.FrameTimes.sample()V | 1 | None | 0 |
| io.github.velowgaw.velow.RenderBudget.prepare(I)V | 1 | None | 0 |
| io.github.velowgaw.velow.RenderBudget.sample(II)V | 1 | None | 0 |
| io.github.velowgaw.velow.modules.Modules.cape()Lio/github/velowgaw/velow/modules/Modules$Cape; | 1 | None | 0 |
| io.github.velowgaw.velow.modules.Modules.cape(Ljava/lang/Object;Ljava/lang/Object;)Lio/github/velowgaw/velow/modules/Modules$Cape; | 1 | None | 0 |
| io.github.velowgaw.velow.modules.Modules.enabled(Lio/github/velowgaw/velow/modules/Modules$Feature;)Z | 1 | None | 0 |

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
| com.mojang.blaze3d.vertex.BufferBuilder.putNormals(JFFF)V | 235 | None | 0 |
| com.mojang.blaze3d.vertex.BufferBuilder.addVertex(FFFIFFIIFFF)V | 164 | None | 0 |
| net.minecraft.client.renderer.StagedVertexBuffer.uploadDrawsToBuffers(Lcom/mojang/renderpearl/api/device/GpuDevice;Ljava/util/List;Lcom/mojang/renderpearl/api/buffers/GpuBuffer;Lcom/mojang/renderpearl/api/buffers/GpuBuffer;II)V | 66 | None | 0 |
| net.minecraft.world.level.levelgen.LegacyRandomSource.next(I)I | 53 | None | 0 |
| net.minecraft.server.level.ServerChunkCache.getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess; | 52 | None | 0 |
| net.minecraft.client.renderer.feature.ItemFeatureRenderer.prepareMainSubmit(Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer$Submit;)V | 43 | None | 0 |
| org.joml.Matrix4f.setTranslation(FFF)Lorg/joml/Matrix4f; | 42 | None | 0 |
| org.joml.Matrix4f.rotate(Lorg/joml/Quaternionfc;Lorg/joml/Matrix4f;)Lorg/joml/Matrix4f; | 38 | None | 0 |
| com.mojang.blaze3d.vertex.ByteBufferBuilder.reserve(I)J | 32 | None | 0 |
| net.minecraft.world.entity.Entity.belowNameDisplay()Lnet/minecraft/network/chat/Component; | 23 | None | 0 |
| net.minecraft.client.renderer.item.ItemStackRenderState.submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V | 21 | None | 0 |
| net.minecraft.util.ZeroBitStorage.get(I)I | 21 | None | 0 |
| net.minecraft.world.level.Level.lambda$getEntities$0(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;Ljava/util/List;Lnet/minecraft/world/entity/Entity;)V | 21 | None | 0 |
| com.google.common.collect.RegularImmutableMap.get(Ljava/lang/Object;[Lcom/google/common/collect/ImmutableMapEntry;I)Ljava/lang/Object; | 20 | None | 0 |
| net.minecraft.client.renderer.extract.LevelExtractor.extractVisibleEntities(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/culling/Frustum;Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/client/renderer/state/level/LevelRenderState;)V | 15 | None | 0 |
| net.minecraft.client.renderer.item.ItemStackRenderState.visitExtents(Ljava/util/function/Consumer;)V | 14 | None | 0 |
| net.minecraft.world.item.ItemStack.isEmpty()Z | 14 | None | 0 |
| java.util.HashMap.getNode(Ljava/lang/Object;)Ljava/util/HashMap$Node; | 13 | None | 0 |
| net.minecraft.world.entity.Entity.commonTick()V | 12 | None | 0 |
| com.mojang.renderpearl.frontend.FrontendRenderPass.setUniform(Ljava/lang/String;Ljava/lang/Object;)V | 11 | None | 0 |

## jdk.ExecutionSample — all_inclusive

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| java.lang.invoke.LambdaForm$DMH.0x000000003f248800.invokeStaticInit(Ljava/lang/Object;Ljava/lang/Object;)V | 1798 | None | 0 |
| java.lang.invoke.LambdaForm$MH.0x000000003f23c800.invokeExact_MT(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V | 1798 | None | 0 |
| net.fabricmc.loader.impl.game.minecraft.MinecraftGameProvider.launch(Ljava/lang/ClassLoader;)V | 1798 | None | 0 |
| net.fabricmc.loader.impl.launch.knot.Knot.launch([Ljava/lang/String;Lnet/fabricmc/api/EnvType;)V | 1798 | None | 0 |
| net.fabricmc.loader.impl.launch.knot.KnotClient.main([Ljava/lang/String;)V | 1798 | None | 0 |
| net.minecraft.client.Minecraft.run()V | 1798 | None | 0 |
| net.minecraft.client.main.Main.main([Ljava/lang/String;)V | 1798 | None | 0 |
| net.minecraft.client.Minecraft.runTick(Z)V | 1784 | None | 0 |
| net.minecraft.client.Minecraft.renderFrame(Z)V | 1365 | None | 0 |
| net.minecraft.client.renderer.GameRenderer.render()V | 998 | None | 0 |
| net.minecraft.client.renderer.GameRenderer.renderLevel()V | 947 | None | 0 |
| net.minecraft.client.renderer.LevelRenderer.render(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Lorg/joml/Vector4f;ZZ)V | 854 | None | 0 |
| net.minecraft.client.renderer.feature.FeatureRenderDispatcher.prepareFrame(Lnet/minecraft/client/renderer/SubmitNodeStorage;)Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame; | 636 | None | 0 |
| net.minecraft.client.renderer.feature.FeatureRenderDispatcher.prepareFrameWithContext(Lnet/minecraft/client/renderer/feature/FeatureFrameContext;Lnet/minecraft/client/renderer/SubmitNodeStorage;)Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame; | 635 | None | 0 |
| net.minecraft.client.renderer.feature.FeatureRenderDispatcher$PreparedGroup.prepare(Lnet/minecraft/client/renderer/feature/FeatureFrameContext;Lnet/minecraft/client/renderer/feature/FeatureRendererMap;Ljava/util/List;)V | 525 | None | 0 |
| net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer.prepareGroup(Lnet/minecraft/client/renderer/feature/FeatureFrameContext;Ljava/util/List;Z)V | 523 | None | 0 |
| net.minecraft.client.renderer.feature.ItemFeatureRenderer.buildGroup(Lnet/minecraft/client/renderer/feature/FeatureFrameContext;Ljava/util/List;)V | 505 | None | 0 |
| net.minecraft.client.renderer.feature.ItemFeatureRenderer.prepareSubmit(Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer$Submit;)V | 491 | None | 0 |
| net.minecraft.client.renderer.feature.ItemFeatureRenderer.prepareMainSubmit(Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer$Submit;)V | 488 | None | 0 |
| com.mojang.blaze3d.vertex.VertexConsumer.putBakedQuad(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/resources/model/geometry/BakedQuad;Lcom/mojang/blaze3d/vertex/QuadInstance;)V | 433 | None | 0 |

## jdk.NativeMethodSample — sampled_top_frame

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| org.lwjgl.opengl.GL32C.nglDrawElementsInstancedBaseVertex(IIIJII)V | 11259 | None | 0 |
| org.lwjgl.opengl.GL45C.glBlitNamedFramebuffer(IIIIIIIIIIII)V | 4364 | None | 0 |
| java.lang.invoke.LambdaForm$MH.0x000000004045d000.invoke(Ljava/lang/Object;JJ)I | 2690 | None | 0 |
| org.lwjgl.opengl.GL43C.nglMultiDrawElementsIndirect(IIJII)V | 2244 | None | 0 |
| org.lwjgl.opengl.GL31C.glDrawArraysInstanced(IIII)V | 646 | None | 0 |
| org.lwjgl.opengl.GL11C.glClear(I)V | 55 | None | 0 |
| org.lwjgl.opengl.GL45C.glCopyNamedBufferSubData(IIJJJ)V | 55 | None | 0 |
| org.lwjgl.opengl.GL11C.glBindTexture(II)V | 14 | None | 0 |
| org.lwjgl.opengl.GL20C.glUseProgram(I)V | 14 | None | 0 |
| org.lwjgl.opengl.GL30C.glBindFramebuffer(II)V | 10 | None | 0 |
| org.lwjgl.opengl.GL45C.nglNamedBufferSubData(IJJJ)V | 8 | None | 0 |
| java.lang.invoke.LambdaForm$MH.0x00000000403c0400.invoke(Ljava/lang/Object;J)J | 7 | None | 0 |
| org.lwjgl.opengl.GL11C.glTexParameteri(III)V | 5 | None | 0 |
| org.lwjgl.opengl.GL11C.glViewport(IIII)V | 5 | None | 0 |
| org.lwjgl.system.JNI.callPV(I[IJ)V | 5 | None | 0 |
| org.lwjgl.opengl.GL11C.glDisable(I)V | 4 | None | 0 |
| org.lwjgl.opengl.GL32C.nglClientWaitSync(JIJ)I | 4 | None | 0 |
| java.lang.invoke.LambdaForm$MH.0x0000000040144c00.invoke(Ljava/lang/Object;JJ)J | 3 | None | 0 |
| org.lwjgl.opengl.GL11C.glPolygonMode(II)V | 3 | None | 0 |
| org.lwjgl.opengl.GL15C.glBindBuffer(II)V | 3 | None | 0 |

## jdk.NativeMethodSample — all_inclusive

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| java.lang.invoke.LambdaForm$DMH.0x000000003f248800.invokeStaticInit(Ljava/lang/Object;Ljava/lang/Object;)V | 21422 | None | 0 |
| java.lang.invoke.LambdaForm$MH.0x000000003f23c800.invokeExact_MT(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V | 21422 | None | 0 |
| net.fabricmc.loader.impl.game.minecraft.MinecraftGameProvider.launch(Ljava/lang/ClassLoader;)V | 21422 | None | 0 |
| net.fabricmc.loader.impl.launch.knot.Knot.launch([Ljava/lang/String;Lnet/fabricmc/api/EnvType;)V | 21422 | None | 0 |
| net.fabricmc.loader.impl.launch.knot.KnotClient.main([Ljava/lang/String;)V | 21422 | None | 0 |
| net.minecraft.client.Minecraft.run()V | 21422 | None | 0 |
| net.minecraft.client.main.Main.main([Ljava/lang/String;)V | 21422 | None | 0 |
| net.minecraft.client.Minecraft.runTick(Z)V | 21390 | None | 0 |
| net.minecraft.client.Minecraft.renderFrame(Z)V | 20768 | None | 0 |
| net.minecraft.client.renderer.GameRenderer.render()V | 13734 | None | 0 |
| net.minecraft.client.renderer.GameRenderer.renderLevel()V | 13618 | None | 0 |
| com.mojang.renderpearl.backend.opengl.GlCommandEncoder.executeDraw(Lcom/mojang/renderpearl/backend/opengl/GlRenderPass;IIILcom/mojang/renderpearl/api/pipeline/IndexType;II)V | 11953 | None | 0 |
| com.mojang.renderpearl.backend.opengl.GlRenderPass.drawIndexed(IIIII)V | 11279 | None | 0 |
| com.mojang.renderpearl.frontend.FrontendRenderPass.drawIndexed(IIIII)V | 11279 | None | 0 |
| org.lwjgl.opengl.GL32C.glDrawElementsInstancedBaseVertex(IIIJII)V | 11259 | None | 0 |
| org.lwjgl.opengl.GL32C.nglDrawElementsInstancedBaseVertex(IIIJII)V | 11259 | None | 0 |
| net.minecraft.client.renderer.LevelRenderer.render(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Lorg/joml/Vector4f;ZZ)V | 10685 | None | 0 |
| com.mojang.blaze3d.framegraph.FrameGraphBuilder.execute(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder$Inspector;)V | 10635 | None | 0 |
| net.minecraft.client.renderer.LevelRenderer$$Lambda.0x00000000408c2a30.run()V | 10571 | None | 0 |
| net.minecraft.client.renderer.LevelRenderer.lambda$addMainPass$0(Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;ZLnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;ZZ)V | 10571 | None | 0 |

## jdk.ObjectAllocationSample — sampled_top_frame

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| com.mojang.blaze3d.vertex.PoseStack$Pose.<init>()V | 3068 | 1773628040 | 0 |
| net.minecraft.client.renderer.SubmitNodeCollection.submitItem(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;III[ILnet/minecraft/client/resources/model/geometry/ItemQuads;Lnet/minecraft/client/renderer/item/ItemStackRenderState$FoilType;)V | 940 | 550645016 | 0 |
| net.minecraft.client.resources.model.cuboid.ItemTransform.apply(ZLcom/mojang/blaze3d/vertex/PoseStack$Pose;)V | 777 | 452249952 | 0 |
| net.minecraft.world.phys.Vec3.atLowerCornerWithOffset(Lnet/minecraft/core/Vec3i;DDD)Lnet/minecraft/world/phys/Vec3; | 662 | 413532496 | 0 |
| java.util.ImmutableCollections$AbstractImmutableList.iterator()Ljava/util/Iterator; | 564 | 350666352 | 0 |
| net.minecraft.client.renderer.entity.ItemEntityRenderer.createRenderState()Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState; | 545 | 329766120 | 0 |
| com.mojang.blaze3d.vertex.PoseStack$Pose.copy()Lcom/mojang/blaze3d/vertex/PoseStack$Pose; | 433 | 251696896 | 0 |
| net.minecraft.client.renderer.item.ItemStackRenderState$LayerRenderState.<init>(Lnet/minecraft/client/renderer/item/ItemStackRenderState;)V | 415 | 251178432 | 0 |
| net.minecraft.client.renderer.item.ItemStackRenderState.<init>()V | 414 | 251414912 | 0 |
| net.minecraft.world.phys.AABB$Builder.build()Lnet/minecraft/world/phys/AABB; | 275 | 161327208 | 0 |
| net.minecraft.client.renderer.entity.EntityRenderer.extractShadow(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/Minecraft;Lnet/minecraft/world/level/Level;)V | 215 | 130452552 | 0 |
| net.minecraft.client.renderer.item.ItemStackRenderState.getModelBoundingBox()Lnet/minecraft/world/phys/AABB; | 199 | 117810952 | 0 |
| net.minecraft.client.renderer.entity.state.ItemClusterRenderState.<init>()V | 187 | 114227736 | 0 |
| com.mojang.renderpearl.frontend.FrontendRenderPass.setUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Lcom/mojang/renderpearl/api/textures/GpuSampler;)V | 135 | 80480504 | 0 |
| net.minecraft.core.BlockPos.relative(Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos; | 132 | 80440456 | 0 |
| net.minecraft.core.BlockPos.containing(DDD)Lnet/minecraft/core/BlockPos; | 128 | 74460040 | 0 |
| java.util.Arrays.copyOf([Ljava/lang/Object;I)[Ljava/lang/Object; | 125 | 78266016 | 0 |
| net.minecraft.client.renderer.entity.state.EntityRenderState.<init>()V | 107 | 62914664 | 0 |
| net.minecraft.client.renderer.item.ItemStackRenderState.visitExtents(Ljava/util/function/Consumer;)V | 107 | 65381792 | 0 |
| java.lang.invoke.DirectMethodHandle.allocateInstance(Ljava/lang/Object;)Ljava/lang/Object; | 106 | 62665184 | 0 |

## jdk.ObjectAllocationSample — all_inclusive

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| java.lang.invoke.LambdaForm$DMH.0x000000003f248800.invokeStaticInit(Ljava/lang/Object;Ljava/lang/Object;)V | 10975 | 6541786448 | 0 |
| java.lang.invoke.LambdaForm$MH.0x000000003f23c800.invokeExact_MT(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V | 10975 | 6541786448 | 0 |
| net.fabricmc.loader.impl.game.minecraft.MinecraftGameProvider.launch(Ljava/lang/ClassLoader;)V | 10975 | 6541786448 | 0 |
| net.fabricmc.loader.impl.launch.knot.Knot.launch([Ljava/lang/String;Lnet/fabricmc/api/EnvType;)V | 10975 | 6541786448 | 0 |
| net.fabricmc.loader.impl.launch.knot.KnotClient.main([Ljava/lang/String;)V | 10975 | 6541786448 | 0 |
| net.minecraft.client.Minecraft.run()V | 10975 | 6541786448 | 0 |
| net.minecraft.client.Minecraft.runTick(Z)V | 10975 | 6541786448 | 0 |
| net.minecraft.client.main.Main.main([Ljava/lang/String;)V | 10975 | 6541786448 | 0 |
| net.minecraft.client.Minecraft.renderFrame(Z)V | 9355 | 5540869640 | 0 |
| net.minecraft.client.renderer.GameRenderer.render()V | 6778 | 3974202256 | 0 |
| net.minecraft.client.renderer.GameRenderer.renderLevel()V | 6605 | 3860357768 | 0 |
| net.minecraft.client.renderer.LevelRenderer.render(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Lorg/joml/Vector4f;ZZ)V | 6383 | 3724736328 | 0 |
| net.minecraft.client.renderer.LevelRenderer.submitFeatures(Lnet/minecraft/client/renderer/state/level/LevelRenderState;Lnet/minecraft/client/renderer/SubmitNodeCollector;Z)V | 5860 | 3407208040 | 0 |
| net.minecraft.client.renderer.LevelRenderer.submitEntities(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/state/level/LevelRenderState;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V | 5832 | 3390459184 | 0 |
| net.minecraft.client.renderer.entity.EntityRenderDispatcher.submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/renderer/state/level/CameraRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V | 5832 | 3390459184 | 0 |
| net.minecraft.client.renderer.entity.ItemEntityRenderer.submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V | 5829 | 3388364448 | 0 |
| net.minecraft.client.renderer.entity.ItemEntityRenderer.submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V | 5829 | 3388364448 | 0 |
| net.minecraft.client.renderer.entity.ItemEntityRenderer.submitMultipleFromCount(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/ItemClusterRenderState;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/phys/AABB;)V | 4437 | 2570818400 | 0 |
| net.minecraft.client.renderer.item.ItemStackRenderState$LayerRenderState.submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V | 4437 | 2570818400 | 0 |
| net.minecraft.client.renderer.item.ItemStackRenderState.submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V | 4437 | 2570818400 | 0 |

## jdk.ObjectAllocationSample — allocated_classes

| Method/class | Samples | Known allocation weight bytes | Missing weights |
| --- | ---: | ---: | ---: |
| org.joml.Matrix4f | 2384 | 1391677056 | 0 |
| org.joml.Matrix3f | 1144 | 660791056 | 0 |
| net.minecraft.client.renderer.feature.ItemFeatureRenderer$Submit | 940 | 550645016 | 0 |
| org.joml.Quaternionf | 778 | 452770992 | 0 |
| net.minecraft.world.phys.Vec3 | 720 | 449082288 | 0 |
| java.util.ImmutableCollections$ListItr | 564 | 350666352 | 0 |
| net.minecraft.client.renderer.entity.state.ItemEntityRenderState | 545 | 329766120 | 0 |
| com.mojang.blaze3d.vertex.PoseStack$Pose | 542 | 318647088 | 0 |
| net.minecraft.client.renderer.item.ItemStackRenderState$LayerRenderState | 299 | 180288856 | 0 |
| net.minecraft.world.phys.AABB | 292 | 172480672 | 0 |
| [Ljava.lang.Object; | 279 | 172831200 | 0 |
| net.minecraft.core.BlockPos | 261 | 155418368 | 0 |
| net.minecraft.world.phys.AABB$Builder | 200 | 118334632 | 0 |
| net.minecraft.client.renderer.item.ItemStackRenderState | 192 | 116737096 | 0 |
| java.util.ArrayList | 162 | 96383552 | 0 |
| com.mojang.renderpearl.util.TextureViewAndSampler | 135 | 80480504 | 0 |
| net.minecraft.core.BlockPos$MutableBlockPos | 122 | 73770040 | 0 |
| [Lnet.minecraft.client.renderer.item.ItemStackRenderState$LayerRenderState; | 115 | 71126056 | 0 |
| org.spongepowered.asm.mixin.injection.callback.CallbackInfo | 101 | 60863552 | 0 |
| net.minecraft.client.renderer.item.ItemStackRenderState$$Lambda.0x00000000409120b0 | 71 | 39668256 | 0 |

## All phase denominators

| Case | Repetition | Phase | Enabled | Execution | Native | Allocation |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| STACKS | 1 | 0 | 0 | 151 | 1100 | 670 |
| STACKS | 1 | 1 | 1 | 94 | 933 | 440 |
| STACKS | 1 | 2 | 1 | 82 | 957 | 444 |
| STACKS | 1 | 3 | 0 | 131 | 1019 | 653 |
| STACKS | 2 | 0 | 0 | 126 | 1018 | 661 |
| STACKS | 2 | 1 | 1 | 90 | 940 | 441 |
| STACKS | 2 | 2 | 1 | 96 | 941 | 441 |
| STACKS | 2 | 3 | 0 | 102 | 990 | 648 |
| STACKS | 3 | 0 | 0 | 118 | 979 | 655 |
| STACKS | 3 | 1 | 1 | 58 | 904 | 451 |
| STACKS | 3 | 2 | 1 | 61 | 951 | 443 |
| STACKS | 3 | 3 | 0 | 92 | 979 | 649 |
| BOOST | 1 | 0 | 0 | 82 | 964 | 651 |
| BOOST | 1 | 1 | 1 | 23 | 668 | 91 |
| BOOST | 1 | 2 | 1 | 31 | 664 | 85 |
| BOOST | 1 | 3 | 0 | 77 | 966 | 637 |
| BOOST | 2 | 0 | 0 | 88 | 964 | 642 |
| BOOST | 2 | 1 | 1 | 23 | 665 | 91 |
| BOOST | 2 | 2 | 1 | 20 | 659 | 84 |
| BOOST | 2 | 3 | 0 | 66 | 949 | 632 |
| BOOST | 3 | 0 | 0 | 68 | 961 | 643 |
| BOOST | 3 | 1 | 1 | 24 | 659 | 96 |
| BOOST | 3 | 2 | 1 | 13 | 649 | 87 |
| BOOST | 3 | 3 | 0 | 82 | 943 | 640 |

## Measurement limits

- Execution/native counts are sampled stack observations, not CPU milliseconds or frame counts.
- Allocation weights are recorded JFR sample weights in bytes, not exact per-method allocated totals.
- Inclusive methods overlap: do not add rows together. Recursive repeats count once per event.
- First-retained means nearest retained source method in the sampled stack, not an exclusive profiler.
- Missing thread/stack/weight and truncated stacks remain explicit. All zero-count phases remain.
- Retained class matching excludes retired accessories and smoke drivers; merged mixins remain unmapped.
- Profile samples are instrumented and are never pooled with timing-mode frame measurements.
- Software-CI data proves no physical-device FPS; the input source determines its cosmetic scope.
