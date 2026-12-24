/**
 * teamBox 배송기사 입력값 정규표현식 검증
 */

// 아이디: 영문/숫자 4~20자
const loginIdRegex = /^[a-zA-Z0-9]{4,20}$/;

// 비밀번호: 영문 + 숫자 + 특수문자를 포함한 8~20자
const passwordRegex =
    /^(?=.*[A-Za-z])(?=.*\d)(?=.*[!@#$%^&*])[A-Za-z\d!@#$%^&*]{8,20}$/;

// 기사명: 한글 2~5자
const driverNameRegex = /^[가-힣]{2,5}$/;

// 연락처: 010-0000-0000 또는 01000000000
const driverTelRegex = /^010-?\d{4}-?\d{4}$/;


function checkDriverForm(isUpdate) {

    const loginId =
        document.querySelector('[name="login_id"]').value.trim();

    const password =
        document.querySelector('[name="password"]').value;

    const driverName =
        document.querySelector('[name="driver_nm"]').value.trim();

    const driverTel =
        document.querySelector('[name="driver_tel"]').value.trim();


    // =================================================
    // 아이디
    // =================================================

    if (!loginIdRegex.test(loginId)) {

        alert(
            '아이디는 영문과 숫자를 사용하여 4~20자로 입력해주세요.'
        );

        document
            .querySelector('[name="login_id"]')
            .focus();

        return false;
    }


    // =================================================
    // 비밀번호
    // 수정 화면에서는 비밀번호를 입력하지 않으면
    // 기존 비밀번호 유지
    // =================================================

    if (!isUpdate || password !== '') {

        if (!passwordRegex.test(password)) {

            alert(
                '비밀번호는 영문, 숫자, 특수문자를 포함하여 8~20자로 입력해주세요.'
            );

            document
                .querySelector('[name="password"]')
                .focus();

            return false;
        }


        const confirm =
            document.querySelector(
                '[name="password_confirm"]'
            ).value;


        if (password !== confirm) {

            alert(
                '비밀번호가 일치하지 않습니다.'
            );

            document
                .querySelector(
                    '[name="password_confirm"]'
                )
                .focus();

            return false;
        }
    }


    // =================================================
    // 기사명
    // =================================================

    if (!driverNameRegex.test(driverName)) {

        alert(
            '기사명은 한글 2~5자로 입력해주세요.'
        );

        document
            .querySelector('[name="driver_nm"]')
            .focus();

        return false;
    }


    // =================================================
    // 연락처
    // 010-0000-0000 형식만 허용
    // =================================================

    if (!driverTelRegex.test(driverTel)) {

        alert(
            '연락처는 010-0000-0000 형식으로 입력해주세요.'
        );

        document
            .querySelector('[name="driver_tel"]')
            .focus();

        return false;
    }


    return true;
}


// =================================================
// 연락처 자동 하이픈
// =================================================

function formatPhone(input) {

    // 숫자만 남김
    let value =
        input.value.replace(/[^0-9]/g, '');


    // =================================================
    // 010이 아닌 번호는 입력하지 않도록 처리
    // =================================================

    if (value.length > 0 && !value.startsWith('010')) {

        input.value = '';

        return;
    }


    // 최대 11자리
    if (value.length > 11) {

        value =
            value.substring(0, 11);
    }


    // =================================================
    // 010
    // =================================================

    if (value.length <= 3) {

        input.value = value;

    }


    // =================================================
    // 010-0000
    // =================================================

    else if (value.length <= 7) {

        input.value =
            value.substring(0, 3)
            + '-'
            + value.substring(3);

    }


    // =================================================
    // 010-0000-0000
    // =================================================

    else {

        input.value =
            value.substring(0, 3)
            + '-'
            + value.substring(3, 7)
            + '-'
            + value.substring(7);
    }
}