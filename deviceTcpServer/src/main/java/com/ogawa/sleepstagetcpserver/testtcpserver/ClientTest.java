package com.ogawa.sleepstagetcpserver.testtcpserver;

import com.ogawa.sleepstagetcpserver.util.CheckSum8Util;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.internal.StringUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;

/**
 * @author yaozhenyang
 * @fileName ClientTest3
 * @createTime 2022-06-22 19:18
 * @email yzy.tao@ogawatech.com.cn
 * @describe
 */
@Slf4j
public class ClientTest {
    private static Selector selector;

    public static void main(String[] args) throws IOException, InterruptedException {

        // 创建通道管理器(Selector)
        selector = Selector.open();

        // 创建通道SocketChannel
        SocketChannel channel = SocketChannel.open();
        // 将通道设置为非阻塞
        channel.configureBlocking(false);

        // 客户端连接服务器，其实方法执行并没有实现连接，需要在handleConnect方法中调channel.finishConnect()才能完成连接
        //channel.connect(new InetSocketAddress("121.43.115.207", 8666));
        channel.connect(new InetSocketAddress("127.0.0.1", 8667));
        //channel.connect(new InetSocketAddress("127.0.0.1", 5001));

        /*
         * 将通道(Channel)注册到通道管理器(Selector)，并为该通道注册selectionKey.OP_CONNECT
         * 注册该事件后，当事件到达的时候，selector.select()会返回，
         * 如果事件没有到达selector.select()会一直阻塞。
         */
        channel.register(selector, SelectionKey.OP_CONNECT);

        while (selector.select() > 0) {

            Set<SelectionKey> selectKeys = selector.selectedKeys();
            Iterator<SelectionKey> keyIterator = selectKeys.iterator();

            while (keyIterator.hasNext()) {
                SelectionKey key = keyIterator.next();
                if (key.isConnectable()) {
                    // 传输通道连接成功 一般用在客户端
                    handleConnect(key);
                } else if (key.isReadable()) {
                    // 传输通道可读
                    handleRead(key);
                } else if (key.isWritable()) {
                    //传输通道可读
                    handleWrite(key);
                }
                //移除处理完的选择键
                keyIterator.remove();
            }

        }

    }

    /**
     * 处理 和服务器端连接成功事件
     */
    private static void handleConnect(SelectionKey key) throws IOException, InterruptedException {

        // 获取与服务端建立连接的通道
        SocketChannel channel = (SocketChannel) key.channel();
        if (channel.isConnectionPending()) {
            // channel.finishConnect()才能完成连接
            channel.finishConnect();
        }

        channel.configureBlocking(false);
        log.info("数据写入通道");
        // 数据写入通道
        //String msg = "Hello Server!";
        //String msg = "FFFF2D063836383734383035393031393338353839383630343931313032313831333834303036020000006437";
        //String msg = "FFFF";
        //String msg = "FFFF2D05B0F8713222110000000000000001000000000000000000000000000000000000000000036F01002FAD";
        //String msg = "FFFF446F515F515E5D51595C58515F5B5D5F505150515F595D285F58595B5851595D5E5B5E5B5A6B0868690DAD";
        //String msg = "FFFF5A6A515F5A5F5C50595D5A5B505C595A515150515F595D505858595B5851585A515D59585A0D79687CAE6C616C335B390E";

        //String msg = "7E030200000400000000000000000000AF000000474B4A4B4C4F4C4B4C4E4B50594E4E4F504E4E4F4E4F4D50514D4D4D4D4D4D4C4A4A4B494A4C49494B4D4D4D4849464747474949FFFFFFFFFFFFFF4848504141413A474A4C4B494B4E4C4E524C4C4C504D4C4D4E4D48484E5746484B45FFFFFFFFFFFFFF424C3D454445424A4A4A4E504E4B4948484A4C4B4B494949494C4D4D4A4A4A4B4A4B55535854474741414A4B4B494B49494A49484B49484848444B4748494A484A4C484B3C464646470000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000DC7E";
        //String msg = "7E02030101036867254d042a5D550745024614D27E";
        //String msg = "7E020403010364E8330352562DAC5D64010000D27E";
        //String msg = "7E";
        //String msg = "7E0203040103DC5475B2EC02DC10C664010000697E7E0203040103DC5475B2EC02DD10C6640100006A7E";
        //String msg ="7E8E7E";
                //channel.write(ByteBuffer.wrap(msg.getBytes()));

        //String msg = "7E0204040105ECDA3B19CD6273C13065486A7E";
        //String msg = "7E0203030110DC5475B2EC025E5D7E";


        //String msg = "7E0204040105DC5475B2EC027B00000022F27E";

        //202402240919测试心跳包
        //String msg = "7E02030301234831B786FA6E4A7E";

        //202402240919测试时间戳转换
        //String msg = "7E020404020684FCE611364ABF1BD965FDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFD383849495959680012122B2B484858586A0F2A2A41415B5B6B0F21214848610321213D3D515162041C1CFAFAFAFAFAFAFAFAFAFAFAFAFAFAFAFAFAFAFDFDFDFDFDFDFDFDFDFDFDFDFDFDFDFD2B3A6CADD9CA9F76401C3C9AE4C982738368383C81CDCA8C666D87965E7D4F3E63AECFA3716E858B6D4E4D74B3C7986D6D8591784E4472B7C5936E798C7C5B525F86BABA8B73818462445793BDAD8C8684624D617180A3BBB18A5B49556181B7C2997C7D6A474370B4C69B726C798C9278554B65A0C4A77B71066F1D077E";

        //String msg = "7E020304020334B7DAD5398ED3CD5A66020000D17E";
        //String msg = "7E0203040104C04E3098F9B24D040000F300FEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFEFE646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464646464000027000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000EA7E";
        //channel.write(ByteBuffer.wrap(hexString2Bytes(msg)));


        //channel.write(ByteBuffer.wrap(hexString2Bytes("0203010103dc5475b30dce0fd76a64010000f27e")));
        //channel.write(ByteBuffer.wrap(hexString2Bytes("7E0203010103DC5475B30DCE0ED76A64010000F17E")));


        // 通道注册到选择器，并且这个通道只对读事件感兴趣
        //channel.register(selector, SelectionKey.OP_READ);



//        while (true) {
//            // 这里可以添加逻辑以根据需要停止循环
//            //channel.writeAndFlush(ByteBuffer.wrap(hexString2Bytes(msg))).sync();
//            System.out.println("发送");
//            channel.write(ByteBuffer.wrap(hexString2Bytes("7E020304020334B7DAD5398ED3CD5A66020000D17E")));
//            Thread.sleep(2000); // 参数是毫秒，所以1000毫秒等于1秒
//        }


        //String msg = "7E020303011034B7DA29D6D2AF7E";
        String msg = "7E0201040350E9F40D68AC7E";
        channel.register(selector, SelectionKey.OP_READ);

        channel.write(ByteBuffer.wrap(hexString2Bytes(msg)));
        System.out.println("发送");

        // 持续打印接收到的消息
//        while (true) {
//            channel.write(ByteBuffer.wrap(hexString2Bytes(msg)));
//            System.out.println("发送");
//            Thread.sleep(2000); // 参数是毫秒，所以1000毫秒等于1秒
//        }
    }

    /**
     * 监听到可读，处理服务端发送过来的信息
     */
    private static void handleRead(SelectionKey key) throws IOException {
        System.out.println("client received msg from server：xxxx");
        SocketChannel channel = (SocketChannel) key.channel();

        // 从通道读取数据到缓冲区
        ByteBuffer buffer = ByteBuffer.allocate(1024);
        channel.read(buffer);

        // 输出服务端响应发送过来的消息
        byte[] data = buffer.array();
        String msg = new String(data).trim();
        if (msg.length() > 0) {
            System.out.println("client received msg from server：" + msg);
        }
    }

    private static void handleWrite(SelectionKey key) {
    }

    public static String bytes2HexString(byte[] b) {
        StringBuilder result = new StringBuilder();
        String hex;
        for (byte value : b) {
            hex = Integer.toHexString(value & 0xFF);
            if (hex.length() == 1) {
                hex = '0' + hex;
            }
            result.append(hex.toUpperCase());
        }
        return result.toString();
    }

    public static byte[] hexString2Bytes(String src) {
        int l = src.length() / 2;
        byte[] ret = new byte[l];
        for (int i = 0; i < l; i++) {
            ret[i] = Integer.valueOf(src.substring(i * 2, i * 2 + 2), 16).byteValue();
        }
        return ret;
    }
}
