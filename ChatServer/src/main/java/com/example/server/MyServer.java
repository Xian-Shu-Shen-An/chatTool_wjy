package com.example.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MyServer {

    // 用来保存所有连接上来的客户端（手机）
    public static List<Socket> clientList = new ArrayList<>();

    public static void main(String[] args) {
        try {
            // 1. 创建服务器，监听 30000 端口
            // 端口号可以在 1024~65535 之间随便选，只要不冲突
            ServerSocket serverSocket = new ServerSocket(30000);
            System.out.println("Server started on port 30000...");

            // 2. 死循环，一直等待客户端连接
            while (true) {
                // accept() 是一个阻塞方法，没人连的时候它就卡在这里等
                Socket socket = serverSocket.accept();

                // 一旦有人连上来，就加到列表里
                clientList.add(socket);
                System.out.println("有一个客户端连接成功！当前在线人数：" + clientList.size());

                // 3. 为这个客户端单独开启一个线程，专门负责接收它发的消息
                new Thread(new ClientHandler(socket)).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 内部类：专门处理每个客户端的通信线程
    static class ClientHandler implements Runnable {
        private Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                // 获取输入流，用来读取客户端发来的数据
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
                );

                String msg;
                // 循环读取，只要客户端发了数据，这里就能读到
                while ((msg = reader.readLine()) != null) {
                    System.out.println("收到消息: " + msg);

                    // === 核心逻辑：转发给所有人 ===
                    broadcastMessage(msg);
                }

            } catch (IOException e) {
                System.out.println("客户端断开连接");
            } finally {
                // 客户端断开后，从列表移除
                clientList.remove(socket);
            }
        }

        // 广播方法：把消息发给列表里的每一个 socket
        private void broadcastMessage(String message) {
            for (Socket s : clientList) {
                try {
                    OutputStream out = s.getOutputStream();
                    // 写入数据，注意要加换行符 \n，因为客户端是按行读取的
                    out.write((message + "\n").getBytes(StandardCharsets.UTF_8));
                    out.flush(); // 强制发送
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}