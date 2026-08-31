package com.ogawa.sleepstagetcpserver.tcpserver;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author yaozhenyang
 * @fileName DecoderHandler
 * @createTime 2023-08-04 14:13
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
@Slf4j
@Component
public class DecoderHandler extends ByteToMessageDecoder {
    public final int BASE_LENGTH = 20;
    public final byte header = 0x7E;
    public final byte ender = 0x7E;

    private String getKeyByCtx(ChannelHandlerContext ctx) {
        String result = "";
        for (String key : ChannelMap.getChannelMap().keySet()) {
            if (ChannelMap.getChannelMap().get(key).equals(ctx.channel())) {
                result = key;
            }
        }
        return result;
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        // 显示十六进制的接收码
        String theChannelMac = getKeyByCtx(ctx);
        log.info("mac：{},length {}, 原始数据：{}", theChannelMac, ByteBufUtil.hexDump(in).length(), ByteBufUtil.hexDump(in));

        // 调用decode方法，获取数据帧
        ByteBuf childBuf = myDecode(in);
        // 如果获得有效数据
        if (childBuf != null) {
            log.info("mac：{},decode数据：{}", theChannelMac, ByteBufUtil.hexDump(childBuf));
            // 将有效数据备份加入接收列表
            out.add(childBuf.copy());
        }
    }

    protected ByteBuf myDecode(ByteBuf in) throws Exception {
        // 可读字节是否大于BASE_LENGTH
        if (in.readableBytes() < BASE_LENGTH) {
            // 等待完整数据包
            return null;
        }
        int beginReader;
        while (true) {
            // 获取包头开始的index
            beginReader = in.readerIndex();
            // 标记包头开始的index
            in.markReaderIndex();

            if (in.readByte() == header) {
                break;
            }
            // 到这里表明没有读取到包头标识，继续往后读取一个字节
            in.resetReaderIndex();
            in.readByte();
            // 等待完整数据包
            if (in.readableBytes() < BASE_LENGTH) {
                return null;
            }
        }

        // 到这表明读取到了头标识
        if (in.readableBytes() < BASE_LENGTH) {
            // 表明 body还未读取完，还原读指针
            in.readerIndex(beginReader);
            return null;
        }
        int endReader;
        while (true) {
            if (in.readByte() == ender && in.readerIndex() > beginReader) {
                // 获取包尾的index
                endReader = in.readerIndex();
                break;
            }
            // 到这里表明没有读取到包尾标识，继续往后读取一个字节
            in.readByte();
            // 等待完整数据包
            if (in.readableBytes() < BASE_LENGTH) {
                return null;
            }
        }
        if (endReader > -1 && (endReader - beginReader) > 20) {
            int length = endReader - beginReader;
            // 获取数据子帧
            ByteBuf frame = in.slice(beginReader, length - 1);
            // 将reader索引设定到帧尾的后面
            in.skipBytes(endReader - beginReader -2);
            log.info("beginReader {},endReader {},length {}", beginReader, endReader,length);
            return frame;
        }
        return null;
    }
}
