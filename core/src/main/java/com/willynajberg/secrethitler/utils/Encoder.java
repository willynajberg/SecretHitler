package com.willynajberg.secrethitler.utils;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class Encoder {

    private static final String characters = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ!?#$@&*/+=_-";
    private static final int length = characters.length();

    public static byte[] intToBytes(int num) {
        return new byte[]{
                (byte) (num >> Byte.SIZE * 3),
                (byte) (num >> Byte.SIZE * 2),
                (byte) (num >> Byte.SIZE),
                (byte) num
        };
    }

    public static int bytesToInt(byte[] bytes) {
        int value = (bytes[3] << (Byte.SIZE * 3));
        value |= (bytes[2] & 0xFF) << (Byte.SIZE * 2);
        value |= (bytes[1] & 0xFF) << (Byte.SIZE);
        value |= (bytes[0] & 0xFF);

        return value;
    }

    public static String reverseString(String str) {
        StringBuilder builder = new StringBuilder();
        builder.append(str);
        builder.reverse();
        return builder.toString();
    }

    public static byte[] reverseArray(byte[] arr) {
        byte[] b = new byte[arr.length];
        int j = arr.length;
        for (byte value : arr) {
            b[j - 1] = value;
            j = j - 1;
        }

        return b;
    }

    public static String encode(InetAddress address) {
        return encode(bytesToInt(address.getAddress()));
    }

    public static String encode(int number) {
        StringBuilder result = new StringBuilder();
        int index = 0;

        while (number >= Math.pow(length, index))
        {
            index++;
        }

        while (index-- > 0)
        {
            int pow = (int) Math.pow(length, index);
            int div = number / pow;
            result.append(characters.charAt(div));
            number -= pow * div;
        }

        return result.toString();
    }

    public static int decode(String str) {
        int result = 0;

        char[] chars = reverseString(str).toCharArray();

        for (int i = 0; i < chars.length; i++) {
            int pow = (int) Math.pow(length, i);
            int ind = characters.indexOf(chars[i]);
            result += (pow * ind);
        }

        return result;
    }

    public static InetAddress decodeToIP(String str) {
        int result = decode(str);

        try {
            byte[] b = intToBytes(result);
            return InetAddress.getByAddress(reverseArray(b));
        } catch (UnknownHostException e) {
            return null;
        }
    }
}
