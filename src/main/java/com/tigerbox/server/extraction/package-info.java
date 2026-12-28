/**
 * 추출 도메인. 원본 파일에서 오더 정보를 뽑아내는 과정을 담당한다.
 *
 * <p>실제 추출은 별도 레포 {@code tigerbox-extractor}(FastAPI)가 수행하고, 이 패키지는 그 서버를 호출하고 결과를 오더로 옮기는 역할만 한다.
 *
 * <p>하위 패키지: {@code service}, {@code client}, {@code dto}
 *
 * <p>외부 호출에는 반드시 타임아웃을 설정한다.
 */
package com.tigerbox.server.extraction;
