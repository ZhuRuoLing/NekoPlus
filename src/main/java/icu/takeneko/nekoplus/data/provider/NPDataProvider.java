package icu.takeneko.nekoplus.data.provider;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.NullMarked;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@NullMarked
public abstract class NPDataProvider<T> implements DataProvider {
    private final Map<ResourceLocation, T> elements = new HashMap<>();
    private final Codec<T> codec;
    private final String prefix;
    private final PackOutput.PathProvider pathProvider;
    private final CompletableFuture<HolderLookup.Provider> holderFuture;

    public NPDataProvider(
        PackOutput output,
        Codec<T> codec,
        String prefix,
        String kind,
        boolean isData,
        CompletableFuture<HolderLookup.Provider> holderLookup
    ) {
        this.codec = codec;
        this.prefix = prefix;
        this.pathProvider = output.createPathProvider(
            isData ? PackOutput.Target.DATA_PACK : PackOutput.Target.RESOURCE_PACK,
            kind
        );
        this.holderFuture = holderLookup;
    }

    protected abstract void addEntries(HolderLookup.Provider registries);

    protected void add(ResourceLocation location, T value) {
        this.elements.put(location, value);
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return this.holderFuture.thenCompose(registries -> this.run(cache, registries));
    }

    private CompletableFuture<?> run(CachedOutput cache, HolderLookup.Provider registries) {
        this.addEntries(registries);
        CompletableFuture<?>[] futures = new CompletableFuture<?>[this.elements.size()];
        int i = 0;
        for (Map.Entry<ResourceLocation, T> entry : this.elements.entrySet()) {
            futures[i++] = DataProvider.saveStable(
                cache,
                registries,
                this.codec,
                entry.getValue(),
                this.pathProvider.json(entry.getKey().withPrefix(this.prefix))
            );
        }
        return CompletableFuture.allOf(futures);
    }
}
