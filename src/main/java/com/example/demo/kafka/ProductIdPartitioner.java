package com.example.demo.kafka;

import com.example.demo.dto.OrderEvent;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.apache.kafka.clients.producer.Partitioner;
import org.apache.kafka.common.Cluster;
import org.apache.kafka.common.PartitionInfo;

public class ProductIdPartitioner implements Partitioner {

    @Override
    public int partition(
            String topic,
            Object key,
            byte[] keyBytes,
            Object value,
            byte[] valueBytes,
            Cluster cluster) {
        List<PartitionInfo> partitions = cluster.partitionsForTopic(topic);
        if (partitions == null || partitions.isEmpty()) {
            return 0;
        }

        Integer productId = productIdFrom(key, value);
        if (productId == null) {
            return ThreadLocalRandom.current().nextInt(partitions.size());
        }
        return Math.floorMod(productId, partitions.size());
    }

    private Integer productIdFrom(Object key, Object value) {
        if (key != null) {
            try {
                return Integer.parseInt(key.toString());
            } catch (NumberFormatException ignored) {
                return key.toString().hashCode();
            }
        }
        if (value instanceof OrderEvent event) {
            return event.getProductId();
        }
        return null;
    }

    @Override
    public void close() {
    }

    @Override
    public void configure(Map<String, ?> configs) {
    }
}
