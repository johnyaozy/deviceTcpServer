package com.ogawa.sleepstagetcpserver.tcpserver;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author yaozhenyang
 * @fileName CustomFrameDecoder
 * @createTime 2023-07-31 15:24
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
@Component
public class CustomFrameDecoder extends ByteToMessageDecoder {
    private final byte header;
    private final byte ender;

    public CustomFrameDecoder() {
        this.header = 0x7E;
        this.ender = 0x7E;
    }

    @Override
    public void decode(ChannelHandlerContext ctx, ByteBuf buffer, List<Object> out) throws Exception {
        // 查找帧头
        int frameHeaderIndex = buffer.bytesBefore(header);
        if (frameHeaderIndex < 0) {
            return; // 没有找到帧头，需要等待数据
        }

        // 读取帧头并解析
        byte[] frameHeader = new byte[frameHeaderIndex];
        buffer.getBytes(buffer.readerIndex(), frameHeader);
        int frameLength = frameHeader[0] & 0xFF; // 解析帧长度

        // 查找帧尾
        int frameEndIndex = buffer.indexOf(buffer.readerIndex(), buffer.writerIndex(), ender);
        if (frameEndIndex < 0) {
            return; // 没有找到帧尾，需要等待数据
        }

        // 读取帧内容并解析
        ByteBuf frameContent = buffer.slice(buffer.readerIndex(), frameLength);
        buffer.skipBytes(frameLength);

        // 读取帧尾并解析
        ByteBuf frameTail = buffer.slice(buffer.readerIndex(), 1);
        buffer.skipBytes(1);

        // 返回解码后的消息
        out.add(frameContent.copy());
    }
}
