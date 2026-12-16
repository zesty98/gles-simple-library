#include "com_gomdev_gles_GLESShader.h"

#include <jni.h>
//#include <GLES2/gl2.h>
//#include <GLES2/gl2ext.h>
#include <GLES3/gl3.h>
#include <GLES3/gl3ext.h>
#include <EGL/egl.h>

#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <android/log.h>
#include <android/asset_manager.h>
#include <android/bitmap.h>

#include <string.h>

#define  LOG_TAG    "gomdev"
#define  LOGI(...)  __android_log_print(ANDROID_LOG_INFO,LOG_TAG,__VA_ARGS__)
#define  LOGE(...)  __android_log_print(ANDROID_LOG_ERROR,LOG_TAG,__VA_ARGS__)

#define MAX_NUM_OF_CACHED_BINARY    5

#define DEBUG

#ifdef __cplusplus
extern "C" {
#endif

typedef struct _BinaryInfo {
    struct _BinaryInfo* next;
    struct _BinaryInfo* prev;
    int length;
    char* name;
    void* binary;
} BinaryInfo;

static BinaryInfo* spRoot = NULL;

//static PFNGLGETPROGRAMBINARYOESPROC glGetProgramBinaryOES = NULL;
//static PFNGLPROGRAMBINARYOESPROC glProgramBinaryOES = NULL;

static int sBinaryFormat = -1;

void removeBinary(BinaryInfo* info) {
    free(info->name);
    free(info->binary);
    free(info);
}

void removeBinaryFromList(BinaryInfo* info, bool needToDelete) {
    BinaryInfo* prevInfo = info->prev;
    BinaryInfo* nextInfo = info->next;

    prevInfo->next = nextInfo;

    if (nextInfo == NULL) {
        if (prevInfo == spRoot) {
            spRoot->prev = NULL;
        } else {
            spRoot->prev = prevInfo;
        }
    } else {
        nextInfo->prev = prevInfo;
    }

    if (needToDelete == true) {
        removeBinary(info);
    }
}

void dump(const char* str) {
    LOGI("dump() %s", str);

    if (spRoot == NULL) {
        return;
    }

    BinaryInfo* info = spRoot->next;

    while(info != NULL) {
        info = info->next;
    }
}

char* copyFileName(const char* fileName) {
    int length = strlen(fileName);
    char* name = (char*) malloc(length + 1);
    memset(name, '\0', length + 1);
    strcpy(name, fileName);

    return name;
}

int getNumOfBinaryInfo() {
    int numOfBinaryInfo = 0;

    if (spRoot == NULL) {
        return 0;
    }

    BinaryInfo* info = spRoot->next;

    while (info != NULL) {
        ++numOfBinaryInfo;
        info = info->next;
    }

    return numOfBinaryInfo;
}

void add(BinaryInfo* info) {
    if (spRoot == NULL) {
        spRoot = (BinaryInfo*) malloc(sizeof(BinaryInfo));
        spRoot->next = NULL;
        spRoot->prev = NULL;
    }

    if (spRoot->prev != NULL) {
        BinaryInfo* lastNode = spRoot->prev;

        lastNode->next = info;
        info->prev = lastNode;
        info->next = NULL;
        spRoot->prev = info;
    } else {
        spRoot->prev = info;
        spRoot->next = info;

        info->next = NULL;
        info->prev = spRoot;
    }

    int numOfBinaryInfo = getNumOfBinaryInfo();
    if (numOfBinaryInfo > MAX_NUM_OF_CACHED_BINARY) {
        if (spRoot->next != NULL) {
            removeBinaryFromList(spRoot->next, true);
        }
    }
    numOfBinaryInfo = getNumOfBinaryInfo();
}

BinaryInfo* find(const char* name) {
    if (spRoot == NULL) {
        return NULL;
    }

    BinaryInfo* info = spRoot->next;

    while(info != NULL) {
        if (strcmp(name, info->name) == 0) {
            return info;
        }
        info = info->next;
    }

    return NULL;
}

void clear() {
    if (spRoot == NULL) {
        return;
    }

    BinaryInfo* info = spRoot->next;
    BinaryInfo* temp = NULL;

    while (info != NULL) {
        temp = info->next;
        removeBinary(info);
        info = temp;
    }

    free(spRoot);
    spRoot = NULL;
}



BinaryInfo* readFile(const char* fileName) {
    FILE *fp = fopen(fileName, "rb");
    if (fp == NULL) {
        LOGE("\treadFile() file open fail");
        return NULL;
    }

    fseek(fp, 0, SEEK_END);
    long length = ftell(fp);
#ifdef DEBUG
    LOGI("\treadFile() length=%ld", length);
#endif
    fseek(fp, 0, SEEK_SET);

    if (length <= 0) {
        LOGE("\treadFile() invalid length %ld", length);
        fclose(fp);
        return NULL;
    }

    void* binary = (GLvoid*) malloc(length);
    if (binary == NULL) {
        LOGE("\treadFile() malloc fail");
        fclose(fp);
        return NULL;
    }

    size_t size = fread(binary, 1, length, fp);

    fclose(fp);

    if (size != (size_t) length) {
        LOGE("\treadFile() file read fail %zu/%ld", size, length);
        free(binary);
        return NULL;
    }

    char* name = copyFileName(fileName);

    BinaryInfo* binaryInfo = (BinaryInfo*) malloc(sizeof(BinaryInfo));
    if (binaryInfo != NULL) {
        binaryInfo->length = (int) length;
        binaryInfo->binary = binary;
        binaryInfo->name = name;
    } else {
        free(name);
        free(binary);
    }

    return binaryInfo;
}

void checkGLError(const char* str) {
#ifdef DEBUG
    int error = 0;
    if ((error = glGetError()) != 0x0) {
        LOGE("%s error=0x%x", str, error);
    }
#endif
}

jstring JNICALL Java_com_gomdev_gles_GLESShader_nGetShaderInfoLog(
        JNIEnv * env, jobject obj, jint shader) {
    GLint infoLen = 0;

    glGetShaderiv(shader, GL_INFO_LOG_LENGTH, &infoLen);
    if (infoLen <= 1) {
        infoLen = 1024;
    }

    char* infoLog = (char*) malloc(sizeof(char) * infoLen);

    glGetShaderInfoLog(shader, infoLen, NULL, infoLog);
    jstring result = env->NewStringUTF(infoLog);

    free(infoLog);

    return result;

}

jstring JNICALL Java_com_gomdev_gles_GLESShader_nGetProgramInfoLog(
        JNIEnv * env, jobject obj, jint program) {
    GLint infoLen = 0;

    glGetProgramiv(program, GL_INFO_LOG_LENGTH, &infoLen);
    if (infoLen <= 1) {
        infoLen = 1024;
    }

    char* infoLog = (char*) malloc(sizeof(char) * infoLen);

    glGetProgramInfoLog(program, infoLen, NULL, infoLog);
    jstring result = env->NewStringUTF(infoLog);

    free(infoLog);

    return result;

}

void JNICALL Java_com_gomdev_gles_GLESShader_nTexSubImage2D
  (JNIEnv *_env, jobject _this, jint target, jint level, jint xoffset, jint yoffset, jint width, jint height, jint format, jint type, jint offset) {
  // offset is a byte offset into the bound GL_PIXEL_UNPACK_BUFFER, not a pointer.
  glTexSubImage2D(target, level, xoffset, yoffset, width, height, format, type, (const void*) (intptr_t) offset);
}

int JNICALL Java_com_gomdev_gles_GLESShader_nRetrieveProgramBinary
(JNIEnv * env, jobject obj, jint program, jstring str)
{
    GLint binaryLength;
    GLvoid* binary;
    FILE* outfile;
    GLenum binaryFormat = 0;

    const char* fileName = env->GetStringUTFChars(str, NULL);
    if(fileName != NULL)
    {
        glGetProgramiv(program, GL_PROGRAM_BINARY_LENGTH, &binaryLength);

        checkGLError("retrieve() glGetProgramiv");

#ifdef DEBUG
        LOGI("retrieve() binaryLength=%d", binaryLength);
#endif
        binary = (GLvoid*)malloc(binaryLength);
        if(binary == NULL)
        {
            LOGE("nRetrieveProgramBinary() malloc fail");
            env->ReleaseStringUTFChars(str, fileName);
            return 0;
        }

//        if (glGetProgramBinaryOES == NULL) {
//            glGetProgramBinaryOES = (PFNGLGETPROGRAMBINARYOESPROC) eglGetProcAddress("glGetProgramBinaryOES");
//        }
        glGetProgramBinary(program, binaryLength, NULL, &binaryFormat, binary);

        checkGLError("retrieve() glGetProgramBinaryOES");

        outfile = fopen(fileName, "wb");
        if(outfile == NULL)
        {
            LOGE("nRetrieveProgramBinary() fileName=%s", fileName);
            LOGE("nRetrieveProgramBinary() fopen error");
            free(binary);
            env->ReleaseStringUTFChars(str, fileName);
            return 0;
        }
        fwrite(binary, binaryLength, 1, outfile);
        fclose(outfile);

        // if binary is already cached, remove cached binary
        char* name = copyFileName(fileName);

        BinaryInfo* info = find(name);
        if (info != NULL) {
            removeBinaryFromList(info, true);
        }

        BinaryInfo* binaryInfo = (BinaryInfo*)malloc(sizeof(BinaryInfo));
        if (binaryInfo != NULL ) {
            binaryInfo->name = name;
            binaryInfo->length = binaryLength;
            binaryInfo->binary = binary;

            add(binaryInfo);
        } else {
            free(name);
            free(binary);
        }

        env->ReleaseStringUTFChars(str, fileName);

        sBinaryFormat = binaryFormat;
    }

    return binaryFormat;
}

int JNICALL Java_com_gomdev_gles_GLESShader_nLoadProgramBinary
(JNIEnv * env, jobject obj, jint program, jint binaryFormat, jstring str)
{
    const char* fileName = env->GetStringUTFChars(str, NULL);

#ifdef DEBUG
    dump("before");
#endif

    if(fileName != NULL)
    {
        BinaryInfo* binaryInfo = find(fileName);
        if(binaryInfo != NULL) {
#ifdef DEBUG
            LOGI("Load() cache hit!!! - %s", fileName);
#endif
            removeBinaryFromList(binaryInfo, false);
            add(binaryInfo);
        } else {
#ifdef DEBUG
            LOGI("Load() cache miss!! - %s", fileName);
#endif
            binaryInfo = readFile(fileName);
            if(binaryInfo == NULL) {
                LOGE("Load() binaryInfo is NULL");
                env->ReleaseStringUTFChars(str, fileName);
                return 0;
            }

            add(binaryInfo);
        }

//        if (glProgramBinaryOES == NULL) {
//            glProgramBinaryOES = (PFNGLPROGRAMBINARYOESPROC) eglGetProcAddress("glProgramBinaryOES");
//        }
        // -1 means the caller does not know the format: use the one retrieved last.
        glProgramBinary(program,
                (binaryFormat != -1) ? binaryFormat : sBinaryFormat,
                binaryInfo->binary,
                binaryInfo->length);

        GLint success;
        glGetProgramiv(program, GL_LINK_STATUS, &success);

        env->ReleaseStringUTFChars(str, fileName);

        if (!success)
        {
            LOGE("nLoadProgramBinary() link fail");
            return 0;
        }

#ifdef DEBUG
        dump("after");
#endif
        return 1;
    }
    else {
        LOGE("nLoadProgramBinary() fileName is NULL");
        return 0;
    }
}

int JNICALL Java_com_gomdev_gles_GLESShader_nFreeBinary(JNIEnv * env, jobject obj) {
    clear();
    return 0;
}

static void* sBuffer = NULL;



void JNICALL Java_com_gomdev_gles_GLESShader_nMapBufferRange
(JNIEnv * env, jobject obj, jint size)
{
    sBuffer = glMapBufferRange(GL_PIXEL_UNPACK_BUFFER, 0, size, GL_MAP_WRITE_BIT);
    if (sBuffer == NULL) {
        LOGE("nMapBufferRange() return null");
    }
}

void JNICALL Java_com_gomdev_gles_GLESShader_nUnmapBuffer
(JNIEnv * env, jobject obj) {
    GLboolean result = glUnmapBuffer(GL_PIXEL_UNPACK_BUFFER);
    if (result == GL_FALSE) {
        LOGE("nUnmapBuffer() return false");
    }
    sBuffer = NULL;
}

void JNICALL Java_com_gomdev_gles_GLESShader_nUploadBuffer
(JNIEnv * env, jobject obj,  jobject bitmap, jint stride, jint x, jint y, jint width, jint height)
{
    if (sBuffer == NULL) {
        LOGE("nUploadBuffer() buffer is not mapped");
        return;
    }

    char* buffer;
    if (AndroidBitmap_lockPixels(env, bitmap, (void**) &buffer) != ANDROID_BITMAP_RESULT_SUCCESS) {
        LOGE("nUploadBuffer() AndroidBitmap_lockPixels fail");
        return;
    }
    int i = 0;
    for (i = 0; i < height; i++) {
        memcpy(((char*)sBuffer) + width * 4 * i, buffer + (y + i) * stride * 4 + x * 4, width * 4);
    }
    AndroidBitmap_unlockPixels(env, bitmap);
}

#ifdef __cplusplus
}
#endif
