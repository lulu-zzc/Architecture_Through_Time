<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { searchByIdsApi } from '@/api/user.js'
import { insertApi, deleteApi } from '@/api/comment.js'
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore.js'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'

const props = defineProps({
    arch: {
        type: Object,
        default: null
    }
})

const emit = defineEmits(['comment-added', 'comment-deleted'])

const loginStore = useLogInAndSignUpStore()

const posting = ref(false)
const deletingIds = ref({})
const commentDraft = ref('')

const usersById = ref({})
const avatarErrors = ref({})

const commentsScroll = ref(null)
const scrollAfterPost = ref(false)

const rawComments = computed(() => {
    const list = props.arch?.commentList
    return Array.isArray(list) ? list : []
})

watch(
    rawComments,
    async (list, _oldList, onCleanup) => {
        let cancelled = false

        onCleanup(() => {
            cancelled = true
        })

        usersById.value = {}
        avatarErrors.value = {}

        const ids = [
            ...new Set(
                list
                    .map(comment => Number(comment.idUser))
                    .filter(id => Number.isInteger(id) && id > 0)
            )
        ]

        if (ids.length === 0) return

        try {
            const requests = []

            for (let i = 0; i < ids.length; i += 100) {
                requests.push(searchByIdsApi(ids.slice(i, i + 100)))
            }

            const results = await Promise.all(requests)
            if (cancelled) return

            if (results.some(result =>
                result?.code !== 1 || !Array.isArray(result.data)
            )) {
                throw new Error('Failed to load comment users')
            }

            const users = results.flatMap(result => result.data)

            usersById.value = Object.fromEntries(
                users
                    .filter(user => user?.id != null)
                    .map(user => [user.id, user])
            )
        } catch (error) {
            if (!cancelled) {
                console.error('Failed to load comment users:', error)
            }
        }
    },
    { immediate: true }
)

const comments = computed(() =>
    rawComments.value.map(comment => ({
        ...comment,
        displayUser: comment.idUser == null
            ? null
            : (
                usersById.value[comment.idUser]
                ?? comment.user
                ?? null
            )
    }))
)

// 只在发布成功、父组件加载到新评论后滚动
watch(rawComments, async (newList, oldList) => {
    if (!scrollAfterPost.value) return

    const oldIds = new Set(
        (oldList ?? []).map(comment => comment.id)
    )

    const hasNewComment = newList.some(
        comment => !oldIds.has(comment.id)
    )

    if (!hasNewComment) return

    scrollAfterPost.value = false
    await nextTick()

    const container = commentsScroll.value
    if (!container) return

    const reduceMotion = window.matchMedia(
        '(prefers-reduced-motion: reduce)'
    ).matches

    container.scrollTo({
        top: container.scrollHeight,
        behavior: reduceMotion ? 'auto' : 'smooth'
    })
})

function handleAvatarError(commentId) {
    avatarErrors.value[commentId] = true
}

function isOwnComment(comment) {
    const myId = Number(loginStore.userMe.id)
    return myId > 0 && Number(comment.idUser) === myId
}

async function postComment() {
    const text = commentDraft.value.trim()
    if (!text || posting.value) return

    if (!loginStore.userMe.id) {
        ElMessage.warning('Please log in to post a comment')
        return
    }

    const idArch = props.arch?.id
    if (!idArch) return

    posting.value = true

    try {
        const result = await insertApi(idArch, text)

        if (result?.code !== 1) {
            ElMessage.error(result?.msg || 'Could not post comment')
            return
        }

        commentDraft.value = ''
        scrollAfterPost.value = true
        emit('comment-added', idArch)
    } catch (error) {
        console.error('Could not post comment:', error)
    } finally {
        posting.value = false
    }
}

async function deleteComment(comment) {
    if (!isOwnComment(comment) || deletingIds.value[comment.id]) {
        return
    }

    deletingIds.value[comment.id] = true

    try {
        const result = await deleteApi(comment.id)

        if (result?.code !== 1) {
            ElMessage.error(result?.msg || 'Could not delete comment')
            return
        }

        emit('comment-deleted', {
            idArch: props.arch?.id,
            commentId: comment.id
        })
    } catch (error) {
        console.error('Could not delete comment:', error)
    } finally {
        deletingIds.value[comment.id] = false
    }
}
</script>

<template>
    <section class="commentsSection" @mousedown.stop>
        <div ref="commentsScroll" class="commentsScroll">
            <div v-if="comments.length === 0" class="emptyState">
                <svg
                    class="emptyIllustration"
                    viewBox="0 0 120 112"
                    fill="none"
                    aria-hidden="true"
                >
                    <path
                        d="M19 7h82c10 0 17 8 17 18v49c0 10-7 18-17 18H37L12 109l10-18C10 90 2 83 2 74V25C2 15 9 7 19 7Z"
                        stroke="#dfd5c4"
                        stroke-width="2.5"
                        stroke-linejoin="round"
                    />
                    <circle cx="44" cy="51" r="5" fill="#d1c8bc" />
                    <circle cx="60" cy="51" r="5" fill="#d1c8bc" />
                    <circle cx="76" cy="51" r="5" fill="#d1c8bc" />
                </svg>

                <h2>No comments yet</h2>
                <p>
                    Be the first to share your thoughts about this building.
                </p>
                <div class="emptyDivider"></div>
            </div>

            <TransitionGroup
                name="comment-appear"
                tag="div"
                class="commentsList"
            >
                <article
                    v-for="comment in comments"
                    :key="comment.id"
                    class="commentCard"
                    :class="{ ownComment: isOwnComment(comment) }"
                >
                    <span class="commentAvatar" aria-hidden="true">
                        <img
                            v-if="
                                comment.displayUser?.avatar
                                && !avatarErrors[comment.id]
                            "
                            :src="comment.displayUser.avatar"
                            alt=""
                            @error="handleAvatarError(comment.id)"
                        >

                        <svg
                            v-else-if="comment.displayUser"
                            viewBox="0 0 40 40"
                            fill="none"
                        >
                            <circle cx="20" cy="14" r="6" />
                            <path d="M8 34c1-9 5-13 12-13s11 4 12 13" />
                        </svg>

                        <svg
                            v-else
                            viewBox="0 0 40 40"
                            fill="none"
                        >
                            <circle cx="20" cy="20" r="15" />
                            <path d="M9 31 31 9" />
                        </svg>
                    </span>

                    <div class="commentMain">
                        <div class="commentTop">
                            <strong class="commentUsername">
                                {{
                                    comment.displayUser?.username
                                    || 'Nonexistent User'
                                }}
                            </strong>

                            <time
                                class="commentTime"
                                :datetime="comment.createTime"
                            >
                                {{
                                    comment.createTime?.replace('T', ' ')
                                    || ''
                                }}
                            </time>
                        </div>

                        <p class="commentText">
                            {{ comment.comment }}
                        </p>
                    </div>

                    <button
                        v-if="isOwnComment(comment)"
                        type="button"
                        class="deleteCommentButton"
                        :disabled="Boolean(deletingIds[comment.id])"
                        :aria-label="`Delete comment ${comment.id}`"
                        title="Delete comment"
                        @click="deleteComment(comment)"
                    >
                        <el-icon><Delete /></el-icon>
                    </button>
                </article>
            </TransitionGroup>
        </div>

        <form class="commentComposer" @submit.prevent="postComment">
            <input
                v-model="commentDraft"
                type="text"
                maxlength="500"
                placeholder="Share your thoughts about this building..."
                aria-label="Write a comment"
                :disabled="posting"
            >

            <button
                type="submit"
                :disabled="posting || !commentDraft.trim()"
            >
                {{ posting ? 'Posting...' : 'Post' }}
            </button>
        </form>
    </section>
</template>

<style scoped>
.commentsSection {
    width: 100%;
    height: 100%;
    box-sizing: border-box;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    color: #302820;
    font-family: 'Inria Serif', Georgia, serif;
}

.commentsScroll {
    flex: 1;
    min-height: 0;
    padding: 8px 12px 12px;
    box-sizing: border-box;
    overflow-y: auto;
    scrollbar-width: thin;
    scrollbar-color: #e0d6c8 transparent;
}

.emptyState {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding-top: 16px;
    text-align: center;
}

.emptyIllustration {
    width: 130px;
    height: 120px;
}

.emptyState h2 {
    margin: 12px 0 3px;
    font-size: 17px;
    font-weight: 600;
}

.emptyState p {
    max-width: 260px;
    margin: 0;
    color: #948778;
    font-size: 13px;
    line-height: 1.25;
}

.emptyDivider {
    align-self: stretch;
    margin: 70px 14px 0;
    border-top: 1px solid #ece5db;
}

.commentsList {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.commentCard {
    position: relative;
    min-width: 0;
    padding: 6px 9px;
    box-sizing: border-box;
    display: grid;
    grid-template-columns: 42px minmax(0, 1fr);
    align-items: start;
    border-radius: 8px;
    background: #E9DDCA;
}

.commentCard.ownComment {
    padding-bottom: 14px;
}

.commentAvatar {
    width: 30px;
    height: 30px;
    box-sizing: border-box;
    display: grid;
    place-items: center;
    overflow: hidden;
    border: 1.5px solid #e1d5c2;
    border-radius: 50%;
    color: #15120f;
}

.commentAvatar img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.commentAvatar svg {
    width: 28px;
    height: 28px;
    stroke: currentColor;
    stroke-width: 1.8;
    stroke-linecap: round;
    stroke-linejoin: round;
}

.commentMain {
    min-width: 0;
}

.commentTop {
    min-width: 0;
    display: flex;
    justify-content: space-between;
    align-items: baseline;
    gap: 5px;
}

.commentUsername {
    overflow: hidden;
    color: #7b6b56;
    font-size: 10px;
    font-weight: 600;
    white-space: nowrap;
    text-overflow: ellipsis;
}

.commentTime {
    flex: none;
    color: #c5b7a5;
    font-size: 8px;
    white-space: nowrap;
}

.commentText {
    margin: 3px 0 0;
    font-size: 10px;
    line-height: 1.1;
    overflow-wrap: anywhere;
    white-space: pre-wrap;
}

.deleteCommentButton {
    position: absolute;
    right: 6px;
    bottom: 4px;
    display: grid;
    place-items: center;
    padding: 0;
    border: 0;
    background: transparent;
    color: #9a8875;
    font-size: 11px;
    cursor: pointer;
}

.deleteCommentButton:hover:not(:disabled) {
    color: #b14f42;
}

.deleteCommentButton:disabled {
    opacity: 0.45;
    cursor: not-allowed;
}

.commentComposer {
    flex: none;
    min-height: 46px;
    margin: 0 3px 5px;
    padding: 4px 5px 4px 8px;
    box-sizing: border-box;
    display: flex;
    align-items: center;
    border: 1px solid #ded0bb;
    border-radius: 6px;
    background: #FAF6F0;
}

.commentComposer input {
    flex: 1;
    min-width: 0;
    border: 0;
    outline: 0;
    background: transparent;
    color: #302820;
    font-family: inherit;
    font-size: 11px;
}

.commentComposer input::placeholder {
    color: #c6b5a0;
}

.commentComposer button {
    width: 62px;
    height: 30px;
    flex: none;
    margin-left: 6px;
    border: 0;
    border-radius: 8px;
    background: #b9952b;
    color: #fff;
    font-family: inherit;
    font-size: 12px;
    font-weight: 600;
    cursor: pointer;
}

.commentComposer button:hover:not(:disabled) {
    background: #a88420;
}

.commentComposer button:disabled {
    opacity: 0.55;
    cursor: not-allowed;
}

.comment-appear-enter-active {
    transition: opacity 0.3s ease, transform 0.3s ease;
}

.comment-appear-enter-from {
    opacity: 0;
    transform: translateY(10px);
}

.comment-appear-leave-active {
    transition: opacity 0.25s ease, transform 0.25s ease;
}

.comment-appear-leave-to {
    opacity: 0;
    transform: translateX(12px) scale(0.97);
}

@media (prefers-reduced-motion: reduce) {
    .comment-appear-enter-active,
    .comment-appear-leave-active {
        transition: none;
    }
}
</style>