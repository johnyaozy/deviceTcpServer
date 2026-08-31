package com.ogawa.sleepstagetcpserver.tcpserver;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author yaozhenyang
 * @fileName MessageDecoderHandler
 * @createTime 2023-05-09 9:56
 * @email yzy.tao@ogawatech.com.cn
 * @describe TCP/IP数据解码器
 */
@Slf4j
@Component
public class MessageDecoderHandler extends ByteToMessageDecoder {

    private final ByteBuf header;
    private final ByteBuf ender;

    public MessageDecoderHandler() {
        this.header = Unpooled.buffer();
        header.writeByte(0x7E);
        this.ender = Unpooled.buffer();
        ender.writeByte(0x7E);
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) {
        //通过连接获取设备的mac地址
        String theChannelMac = ChannelMap.getMacByChannel(ctx);
        log.info("mac:[{}],length:[{}],firsthandData:[{}]", theChannelMac, ByteBufUtil.hexDump(in).length(), ByteBufUtil.hexDump(in));
//        if (in.readByte() == 0x7E) {
//            log.info("从头读到7E");
//        }
//        if (!ByteBufUtil.hexDump(in).startsWith("7e")
//            //        || ByteBufUtil.hexDump(in).length() > 1520
//        ) {
//            in.skipBytes(in.readableBytes());
//        } else {
        //if (ByteBufUtil.hexDump(in).startsWith("7e") && ByteBufUtil.hexDump(in).endsWith("7e")) {
        // 调用decode方法，获取数据帧
        ByteBuf childBuf = decode(in);
        // 如果获得有效数据
        if (childBuf != null) {
            log.info("mac:[{}],decodeData:[{}]", theChannelMac, ByteBufUtil.hexDump(childBuf));
            // 将有效数据备份加入接收列表
            out.add(childBuf.copy());
        }
        //}
        //}
    }

    protected ByteBuf decode(ByteBuf buf) {
        int beginIndex = buf.readerIndex();
        //最小的有效消息包长11个字节
        int minLength = 11;

        //若收到消息小于最小长度，则还未读取到完整的消息,bufferIn.readableBytes() 会小于minLength,并重置bufferIn的readerIndex,退出,等待下个包
        if (buf.readableBytes() < minLength) {
            buf.readerIndex(beginIndex);
            return null;
        }

        // 帧头起始位置
        int sliceStart = 0;
        // 帧尾起始位置
        int sliceEnd = 0;
        // 数据帧
        ByteBuf frame;
        // 帧头是存在
        if (header != null) {
            // 获取帧头位置
            int index = ByteBufUtil.indexOf(header, buf);

            //log.info("获取帧头位置：{}",index);

            // 帧头第一次出现位置找到
            if (index > -1 && index < buf.capacity()) {
                // 舍弃帧头前面的数据
                buf.readerIndex(index + 1);
            }
            // 将帧头位置保存
            sliceStart = index + 1;
        }
        // 帧尾存在
        if (ender != null) {
            // 获取帧尾的起始位置
            int endIndex = ByteBufUtil.indexOf(ender, buf);

            // 保存帧尾的位置
            sliceEnd = endIndex;

            //System.out.println("帧头:" + sliceStart + "，帧尾" + endIndex);
            // 帧尾找到，并且在帧头的后面的至少一位后，防止空7e7e
            if (endIndex > -1 && endIndex > sliceStart + 1 && endIndex < buf.capacity()) {
                // 计算数据帧的长度：帧尾的起始位置-帧头的起始位置-帧头的长度
                assert header != null;
                int length = sliceEnd - sliceStart - header.readableBytes();
                // 获取数据子帧
                frame = buf.slice(sliceStart - 2 + header.readableBytes(), length + 3);
                // 将reader索引设定到帧尾的后面
                buf.skipBytes(sliceEnd - sliceStart + ender.readableBytes());
                // 将数据帧返回
                return frame;
            } else {
                buf.readerIndex(beginIndex);
                return null;
            }
        }
//        //去掉剩余的垃圾数据
//        if (sliceEnd == -1) {
//            //将可读数据设置为0
//            buf.skipBytes(buf.readableBytes());
//        }
        return null;
    }

    //通过连接获取设备的mac地址
    private String getKeyByCtx(ChannelHandlerContext ctx) {
        String result = "";
        for (String key : ChannelMap.getChannelMap().keySet()) {
            if (ChannelMap.getChannelMap().get(key).equals(ctx.channel())) {
                result = key;
            }
        }
        return result;
    }
}
