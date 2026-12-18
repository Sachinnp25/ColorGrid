package com.Sachin.colorgrid;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;

public abstract class VolleyMultipartRequest
        extends Request<NetworkResponse> {

    private final String twoHyphens = "--";
    private final String lineEnd = "\r\n";
    private final String boundary = "apiclient-" + System.currentTimeMillis();

    private Response.Listener<NetworkResponse> mListener;

    public VolleyMultipartRequest(
            int method,
            String url,
            Response.Listener<NetworkResponse> listener,
            Response.ErrorListener errorListener) {

        super(method, url, errorListener);

        this.mListener = listener;
    }

    @Override
    public String getBodyContentType() {

        return "multipart/form-data;boundary=" + boundary;
    }

    @Override
    protected Response<NetworkResponse> parseNetworkResponse(
            NetworkResponse response) {

        return Response.success(
                response,
                HttpHeaderParser.parseCacheHeaders(response)
        );
    }

    @Override
    protected void deliverResponse(NetworkResponse response) {

        mListener.onResponse(response);
    }

    @Override
    public byte[] getBody()
            throws AuthFailureError {

        ByteArrayOutputStream bos =
                new ByteArrayOutputStream();

        DataOutputStream dos =
                new DataOutputStream(bos);

        try {

            // TEXT PARAMS
            Map<String, String> params = getParams();

            if (params != null && params.size() > 0) {

                for (Map.Entry<String, String> entry :
                        params.entrySet()) {

                    buildTextPart(
                            dos,
                            entry.getKey(),
                            entry.getValue()
                    );
                }
            }

            // FILE PARAMS
            Map<String, DataPart> data =
                    getByteData();

            if (data != null && data.size() > 0) {

                for (Map.Entry<String, DataPart> entry :
                        data.entrySet()) {

                    buildDataPart(
                            dos,
                            entry.getValue(),
                            entry.getKey()
                    );
                }
            }

            dos.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd);

            return bos.toByteArray();

        } catch (IOException e) {

            e.printStackTrace();
        }

        return null;
    }

    private void buildTextPart(
            DataOutputStream dataOutputStream,
            String parameterName,
            String parameterValue)
            throws IOException {

        dataOutputStream.writeBytes(twoHyphens + boundary + lineEnd);

        dataOutputStream.writeBytes(
                "Content-Disposition: form-data; name=\""
                        + parameterName + "\""
                        + lineEnd);

        dataOutputStream.writeBytes(lineEnd);

        dataOutputStream.writeBytes(parameterValue);

        dataOutputStream.writeBytes(lineEnd);
    }

    private void buildDataPart(
            DataOutputStream dataOutputStream,
            DataPart dataFile,
            String inputName)
            throws IOException {

        dataOutputStream.writeBytes(twoHyphens + boundary + lineEnd);

        dataOutputStream.writeBytes(
                "Content-Disposition: form-data; "
                        + "name=\"" + inputName + "\"; "
                        + "filename=\"" + dataFile.getFileName() + "\""
                        + lineEnd);

        if (dataFile.getType() != null
                && !dataFile.getType().trim().isEmpty()) {

            dataOutputStream.writeBytes(
                    "Content-Type: "
                            + dataFile.getType()
                            + lineEnd);
        }

        dataOutputStream.writeBytes(lineEnd);

        dataOutputStream.write(dataFile.getContent());

        dataOutputStream.writeBytes(lineEnd);
    }

    protected Map<String, String> getParams()
            throws AuthFailureError {

        return null;
    }

    protected Map<String, DataPart> getByteData()
            throws AuthFailureError {

        return null;
    }

    public class DataPart {

        private String fileName;

        private byte[] content;

        private String type;

        public DataPart(
                String name,
                byte[] data,
                String mimeType) {

            fileName = name;

            content = data;

            type = mimeType;
        }

        public String getFileName() {
            return fileName;
        }

        public byte[] getContent() {
            return content;
        }

        public String getType() {
            return type;
        }
    }
}