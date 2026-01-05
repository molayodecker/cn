package com.facebook.imagepipeline.producers;

import com.facebook.cache.common.CacheKey;
import com.facebook.common.internal.ImmutableMap;
import com.facebook.common.references.CloseableReference;
import com.facebook.imagepipeline.cache.CacheKeyFactory;
import com.facebook.imagepipeline.cache.MemoryCache;
import com.facebook.imagepipeline.image.EncodedImage;
import com.facebook.imagepipeline.memory.PooledByteBuffer;
import com.facebook.imagepipeline.request.ImageRequest;
import en.openvem.standardv2.module.mysqlite.goodsdata.ConfigData;

/* loaded from: classes2.dex */
public class EncodedMemoryCacheProducer implements Producer<EncodedImage> {
    static final String PRODUCER_NAME = "EncodedMemoryCacheProducer";
    static final String VALUE_FOUND = "cached_value_found";
    private final CacheKeyFactory mCacheKeyFactory;
    private final Producer<EncodedImage> mInputProducer;
    private final MemoryCache<CacheKey, PooledByteBuffer> mMemoryCache;

    public EncodedMemoryCacheProducer(MemoryCache<CacheKey, PooledByteBuffer> memoryCache, CacheKeyFactory cacheKeyFactory, Producer<EncodedImage> inputProducer) {
        this.mMemoryCache = memoryCache;
        this.mCacheKeyFactory = cacheKeyFactory;
        this.mInputProducer = inputProducer;
    }

    @Override // com.facebook.imagepipeline.producers.Producer
    public void produceResults(Consumer<EncodedImage> consumer, ProducerContext producerContext) {
        String requestId = producerContext.getId();
        ProducerListener listener = producerContext.getListener();
        listener.onProducerStart(requestId, PRODUCER_NAME);
        ImageRequest imageRequest = producerContext.getImageRequest();
        final CacheKey cacheKey = this.mCacheKeyFactory.getEncodedCacheKey(imageRequest, producerContext.getCallerContext());
        CloseableReference<PooledByteBuffer> cachedReference = this.mMemoryCache.get(cacheKey);
        try {
            if (cachedReference != null) {
                EncodedImage cachedEncodedImage = new EncodedImage(cachedReference);
                try {
                    listener.onProducerFinishWithSuccess(requestId, PRODUCER_NAME, listener.requiresExtraMap(requestId) ? ImmutableMap.of(VALUE_FOUND, ConfigData.CONFIG_TRUE) : null);
                    consumer.onProgressUpdate(1.0f);
                    consumer.onNewResult(cachedEncodedImage, true);
                    return;
                } finally {
                    EncodedImage.closeSafely(cachedEncodedImage);
                }
            }
            if (producerContext.getLowestPermittedRequestLevel().getValue() >= ImageRequest.RequestLevel.ENCODED_MEMORY_CACHE.getValue()) {
                listener.onProducerFinishWithSuccess(requestId, PRODUCER_NAME, listener.requiresExtraMap(requestId) ? ImmutableMap.of(VALUE_FOUND, ConfigData.CONFIG_FALSE) : null);
                consumer.onNewResult(null, true);
            } else {
                Consumer<EncodedImage> consumerOfInputProducer = new DelegatingConsumer<EncodedImage, EncodedImage>(consumer) { // from class: com.facebook.imagepipeline.producers.EncodedMemoryCacheProducer.1
                    @Override // com.facebook.imagepipeline.producers.BaseConsumer
                    public void onNewResultImpl(EncodedImage newResult, boolean isLast) {
                        if (!isLast || newResult == null) {
                            getConsumer().onNewResult(newResult, isLast);
                            return;
                        }
                        CloseableReference<PooledByteBuffer> ref = newResult.getByteBufferRef();
                        if (ref != null) {
                            try {
                                CloseableReference<PooledByteBuffer> cachedResult = EncodedMemoryCacheProducer.this.mMemoryCache.cache(cacheKey, ref);
                                if (cachedResult != null) {
                                    try {
                                        EncodedImage cachedEncodedImage2 = new EncodedImage(cachedResult);
                                        cachedEncodedImage2.copyMetaDataFrom(newResult);
                                        try {
                                            getConsumer().onProgressUpdate(1.0f);
                                            getConsumer().onNewResult(cachedEncodedImage2, true);
                                            return;
                                        } finally {
                                            EncodedImage.closeSafely(cachedEncodedImage2);
                                        }
                                    } finally {
                                        CloseableReference.closeSafely(cachedResult);
                                    }
                                }
                            } finally {
                                CloseableReference.closeSafely(ref);
                            }
                        }
                        getConsumer().onNewResult(newResult, true);
                    }
                };
                listener.onProducerFinishWithSuccess(requestId, PRODUCER_NAME, listener.requiresExtraMap(requestId) ? ImmutableMap.of(VALUE_FOUND, ConfigData.CONFIG_FALSE) : null);
                this.mInputProducer.produceResults(consumerOfInputProducer, producerContext);
            }
        } finally {
            CloseableReference.closeSafely(cachedReference);
        }
    }
}
